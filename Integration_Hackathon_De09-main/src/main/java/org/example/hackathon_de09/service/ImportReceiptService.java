package org.example.hackathon_de09.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hackathon_de09.dto.CreateImportReceiptRequest;
import org.example.hackathon_de09.dto.ImportItemRequest;
import org.example.hackathon_de09.model.constant.ImportReceiptStatus;
import org.example.hackathon_de09.model.entity.ImportDetail;
import org.example.hackathon_de09.model.entity.ImportReceipt;
import org.example.hackathon_de09.model.entity.Material;
import org.example.hackathon_de09.model.entity.Staff;
import org.example.hackathon_de09.repository.ImportDetailRepository;
import org.example.hackathon_de09.repository.ImportReceiptRepository;
import org.example.hackathon_de09.repository.MaterialRepository;
import org.example.hackathon_de09.repository.StaffRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImportReceiptService {

    private final StaffRepository staffRepository;
    private final MaterialRepository materialRepository;
    private final ImportReceiptRepository importReceiptRepository;
    private final ImportDetailRepository importDetailRepository;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Transactional(rollbackFor = Exception.class)
    public String createImportReceipt(CreateImportReceiptRequest request) {
        if (request == null) {
            return "Lỗi: Dữ liệu yêu cầu tạo phiếu nhập kho không hợp lệ (null).";
        }
        return processCreateImportReceipt(request.staffPhone(), request.staffName(), request.items());
    }

    @Transactional(rollbackFor = Exception.class)
    public String processCreateImportReceipt(String staffPhone, String staffName, List<ImportItemRequest> items) {
        log.info("Bắt đầu quy trình tạo phiếu nhập kho: staffPhone={}, staffName={}, itemsCount={}",
                staffPhone, staffName, items != null ? items.size() : 0);

        if (staffPhone == null || staffPhone.isBlank()) {
            return "Lỗi tạo phiếu nhập kho: Số điện thoại nhân viên (staffPhone) không được để trống.";
        }

        if (items == null || items.isEmpty()) {
            return "Lỗi tạo phiếu nhập kho: Danh sách vật tư cần nhập (items) không được để trống.";
        }

        Optional<Staff> staffOpt = staffRepository.findByPhone(staffPhone.trim());
        Staff staff;
        if (staffOpt.isPresent()) {
            staff = staffOpt.get();
        } else {
            if (staffName != null && !staffName.isBlank()) {
                log.info("Không tìm thấy nhân viên với SĐT {}, tiến hành tạo mới nhân viên '{}'...", staffPhone,
                        staffName);
                staff = staffRepository.save(new Staff(null, staffName.trim(), staffPhone.trim(), null, null));
            } else {
                return String.format(
                        "Lỗi tạo phiếu nhập kho: Không tìm thấy nhân viên nào có số điện thoại '%s' trong hệ thống.",
                        staffPhone);
            }
        }

        List<Material> matchedMaterials = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            ImportItemRequest item = items.get(i);
            if (item == null || item.materialName() == null || item.materialName().isBlank()) {
                return String.format("Lỗi tạo phiếu nhập kho: Tên vật tư ở dòng %d bị trống.", i + 1);
            }
            if (item.quantity() == null || item.quantity() <= 0) {
                return String.format(
                        "Lỗi tạo phiếu nhập kho: Số lượng nhập cho vật tư '%s' phải lớn hơn 0 (hiện tại: %s).",
                        item.materialName(), item.quantity());
            }

            String matName = item.materialName().trim();
            Optional<Material> matOpt = materialRepository.findByNameIgnoreCase(matName);
            if (matOpt.isEmpty()) {
                List<Material> partialMatches = materialRepository.findByNameContainingIgnoreCase(matName);
                if (!partialMatches.isEmpty()) {
                    matOpt = Optional.of(partialMatches.get(0));
                }
            }

            if (matOpt.isEmpty()) {
                log.warn("Vật tư '{}' không tồn tại trong cơ sở dữ liệu. Huỷ bỏ tạo phiếu nhập kho!", matName);
                return String.format("Lỗi tạo phiếu nhập: Vật tư '%s' không tồn tại trong danh mục hệ thống kho. " +
                        "Vui lòng kiểm tra lại tên vật tư hoặc thêm vật tư vào danh mục trước khi nhập kho.", matName);
            }

            matchedMaterials.add(matOpt.get());
        }

        ImportReceipt receipt = new ImportReceipt();
        receipt.setStaff(staff);
        receipt.setImportReceiptDate(LocalDateTime.now());
        receipt.setStatus(ImportReceiptStatus.IMPORTED);
        receipt.setTotalAmount(BigDecimal.ZERO);
        receipt.setNote("Tạo tự động qua AI Chatbot");
        receipt = importReceiptRepository.save(receipt);

        BigDecimal totalAmount = BigDecimal.ZERO;
        StringBuilder detailsReport = new StringBuilder();

        for (int i = 0; i < items.size(); i++) {
            ImportItemRequest item = items.get(i);
            Material material = matchedMaterials.get(i);
            int quantity = item.quantity();
            BigDecimal unitPrice = material.getPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

            ImportDetail detail = new ImportDetail();
            detail.setImportReceipt(receipt);
            detail.setMaterial(material);
            detail.setQuantity(quantity);
            detail.setUnitPrice(unitPrice);
            importDetailRepository.save(detail);

            int oldStock = material.getStock() != null ? material.getStock() : 0;
            int newStock = oldStock + quantity;
            material.setStock(newStock);
            materialRepository.save(material);

            totalAmount = totalAmount.add(lineTotal);

            detailsReport.append(String.format(
                    "  + %s: Số lượng nhập: %d (Tồn kho cũ: %d -> Tồn kho mới: %d) | Đơn giá: %,.0f VNĐ | Thành tiền: %,.0f VNĐ\n",
                    material.getName(), quantity, oldStock, newStock, unitPrice, lineTotal));
        }

        receipt.setTotalAmount(totalAmount);
        importReceiptRepository.save(receipt);

        log.info("Tạo phiếu nhập kho thành công! ID={}, Tổng tiền={}", receipt.getId(), totalAmount);

        return String.format("Tạo phiếu nhập kho thành công!\n" +
                "- Mã phiếu nhập: #%d\n" +
                "- Nhân viên thực hiện: %s (SĐT: %s)\n" +
                "- Thời gian tạo: %s\n" +
                "- Trạng thái: %s\n" +
                "- Ghi chú: %s\n" +
                "- Chi tiết các mặt hàng đã nhập:\n%s" +
                "- Tổng giá trị phiếu nhập: %,.0f VNĐ",
                receipt.getId(),
                staff.getFullName(),
                staff.getPhone(),
                receipt.getImportReceiptDate().format(DATE_TIME_FORMATTER),
                receipt.getStatus(),
                receipt.getNote(),
                detailsReport.toString(),
                totalAmount);
    }
}
