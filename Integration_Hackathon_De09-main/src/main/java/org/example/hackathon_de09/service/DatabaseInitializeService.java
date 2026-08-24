package org.example.hackathon_de09.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hackathon_de09.model.entity.*;
import org.example.hackathon_de09.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DatabaseInitializeService {

    private final MaterialGroupRepository materialGroupRepository;
    private final MaterialRepository materialRepository;
    private final StaffRepository staffRepository;

    @PostConstruct
    public void initializeDatabase() {
        if (materialGroupRepository.count() == 0) {
            log.info("Initializing sample data for SmartWarehouse De09...");
            MaterialGroup mg1 = materialGroupRepository.save(new MaterialGroup(null, "Kim khí xây dựng", "Các loại sắt, thép, kim loại phục vụ xây dựng và gia công"));
            MaterialGroup mg2 = materialGroupRepository.save(new MaterialGroup(null, "Linh kiện điện tử", "Bo mạch, tụ điện, vi xử lý và linh kiện điện tử"));
            MaterialGroup c1 = materialGroupRepository.save(new MaterialGroup(null, "Type A", "Description A"));
            MaterialGroup c2 = materialGroupRepository.save(new MaterialGroup(null, "Type B", "Description B"));
            
            materialRepository.saveAll(List.of(
                new Material(null, "Thép tấm", "Thép tấm chịu lực SS400 độ dày 5mm", new BigDecimal("350000"), 120, null, mg1),
                new Material(null, "Thép cuộn cán nóng", "Thép cuộn cán nóng phi 10", new BigDecimal("550000"), 80, null, mg1),
                new Material(null, "Điện trở 10k", "Điện trở dán SMD 0805 10k Ohm", new BigDecimal("500"), 5000, null, mg2),
                new Material(null, "Tụ điện 100uF", "Tụ hoá nhôm 100uF 50V", new BigDecimal("2500"), 1500, null, mg2),
                new Material(null, "Item 1", "Desc 1", new BigDecimal("100000"), 50, null, c1),
                new Material(null, "Item 2", "Desc 2", new BigDecimal("200000"), 30, null, c2)
            ));
            
            staffRepository.saveAll(List.of(
                new Staff(null, "Nguyễn Văn An", "0901234567", "an.nguyen@smartwarehouse.vn", "Lô B12 KCN Tân Bình, TP.HCM"),
                new Staff(null, "Trần Thị Bình", "0912345678", "binh.tran@smartwarehouse.vn", "Lô C5 KCN Quang Minh, Hà Nội"),
                new Staff(null, "User A", "0987654321", "a@example.com", "Address A"),
                new Staff(null, "User B", "0976543210", "b@example.com", "Address B")
            ));
            log.info("Initialized sample data successfully!");
        }
    }
}
