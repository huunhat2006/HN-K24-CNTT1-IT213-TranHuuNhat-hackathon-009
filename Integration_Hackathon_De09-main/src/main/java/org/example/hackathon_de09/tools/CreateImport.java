package org.example.hackathon_de09.tools;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hackathon_de09.dto.CreateImportReceiptRequest;
import org.example.hackathon_de09.dto.ImportItemRequest;
import org.example.hackathon_de09.service.ImportReceiptService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreateImport {

    private final ImportReceiptService importReceiptService;

    @Tool(description = "Tự động lập phiếu nhập kho hàng hoá/vật tư vào hệ thống SmartWarehouse. " +
            "Yêu cầu cung cấp: số điện thoại nhân viên (staffPhone), họ tên nhân viên (staffName - không bắt buộc nếu nhân viên đã có sẵn), "
            +
            "và danh sách các mặt hàng cần nhập (items) gồm tên vật tư (materialName) và số lượng nhập (quantity). " +
            "Công cụ sẽ tự động kiểm tra xem tất cả các vật tư có tồn tại trong danh mục hệ thống hay không trước khi tạo phiếu, "
            +
            "cộng đúng số lượng tồn kho và tính tổng giá trị tiền hàng.")
    public String createImportReceipt(
            @ToolParam(description = "Yêu cầu tạo phiếu nhập kho bao gồm số điện thoại nhân viên và danh sách vật tư kèm số lượng") CreateImportReceiptRequest request) {

        log.info("Tool calling createImportReceipt: {}", request);
        return importReceiptService.createImportReceipt(request);
    }
}
