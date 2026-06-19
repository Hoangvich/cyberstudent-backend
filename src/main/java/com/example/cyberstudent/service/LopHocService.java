package com.example.cyberstudent.service;

import com.example.cyberstudent.dto.request.LopHocRequest;
import com.example.cyberstudent.dto.response.LopHocResponse;
import com.example.cyberstudent.dto.response.PageResponse;
import com.example.cyberstudent.entity.LopHoc;
import com.example.cyberstudent.exception.FieldValidationException;
import com.example.cyberstudent.exception.ResourceNotFoundException;
import com.example.cyberstudent.repository.HocSinhRepository;
import com.example.cyberstudent.repository.LopHocRepository;
import com.example.cyberstudent.repository.LopHocSpec;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LopHocService {

    private final LopHocRepository repository;
    private final HocSinhRepository hocSinhRepository;

    public PageResponse<LopHocResponse> getPage(String keyword, String maGiangVien, Boolean loaiLop,
                                                int page, int size) {
        Page<LopHoc> result = repository.findAll(
                LopHocSpec.filter(keyword, maGiangVien, loaiLop),
                PageRequest.of(page, size, Sort.by("maLop"))
        );

        List<String> maLopsTrongTrang = result.getContent().stream()
                .map(LopHoc::getMaLop)
                .toList();

        Map<String, Integer> soHocSinhMap = maLopsTrongTrang.isEmpty()
                ? Map.of()
                : hocSinhRepository.countByMaLopIn(maLopsTrongTrang).stream()
                    .collect(Collectors.toMap(
                            row -> (String) row[0],
                            row -> ((Long) row[1]).intValue()
                    ));

        return new PageResponse<>(
                result.getContent().stream()
                        .map(lh -> toResponse(lh, soHocSinhMap.getOrDefault(lh.getMaLop(), 0)))
                        .toList(),
                page, size, result.getTotalElements()
        );
    }

    public Optional<LopHocResponse> getById(String maLop) {
        int soHocSinh = (int) hocSinhRepository.countByMaLop(maLop);
        return repository.findById(maLop).map(lh -> toResponse(lh, soHocSinh));
    }

    @Transactional
    public LopHocResponse create(LopHocRequest request) {
        String maLop = request.getMaLop().trim();
        if (repository.existsById(maLop)) {
            throw new FieldValidationException("maLop", "Mã lớp '" + maLop + "' đã tồn tại");
        }
        return toResponse(repository.save(toEntity(request)), 0);
    }

    @Transactional
    public LopHocResponse update(String maLop, LopHocRequest request) {
        LopHoc existing = repository.findById(maLop)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lớp học: " + maLop));
        existing.setTenLop(request.getTenLop().trim());
        existing.setMaGiangVien(blankToNull(request.getMaGiangVien()));
        existing.setSoHocSinh(request.getSoHocSinh());
        existing.setLoaiLop(request.getLoaiLop() != null ? request.getLoaiLop() : false);
        existing.setGhiChu(blankToNull(request.getGhiChu()));
        int soHocSinh = (int) hocSinhRepository.countByMaLop(maLop);
        return toResponse(repository.save(existing), soHocSinh);
    }

    @Transactional
    public void delete(String maLop) {
        if (!repository.existsById(maLop)) {
            throw new ResourceNotFoundException("Không tìm thấy lớp học: " + maLop);
        }
        repository.deleteById(maLop);
    }

    public byte[] getAnhLop(String maLop) {
        return repository.findById(maLop).map(LopHoc::getAnhLop).orElse(null);
    }

    public String getAnhContentType(String maLop) {
        return repository.findById(maLop)
                .map(lh -> lh.getAnhContentType() != null ? lh.getAnhContentType() : "image/jpeg")
                .orElse("image/jpeg");
    }


    @Transactional
    public void saveAnhLop(String maLop, byte[] data, String contentType) {
        LopHoc lh = repository.findById(maLop)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lớp học: " + maLop));
        lh.setAnhLop(data);
        lh.setAnhContentType(contentType);
        repository.save(lh);
    }


    private LopHoc toEntity(LopHocRequest req) {
        LopHoc lh = new LopHoc();
        lh.setMaLop(req.getMaLop().trim());
        lh.setTenLop(req.getTenLop().trim());
        lh.setMaGiangVien(blankToNull(req.getMaGiangVien()));
        lh.setSoHocSinh(req.getSoHocSinh());
        lh.setLoaiLop(req.getLoaiLop() != null ? req.getLoaiLop() : false);
        lh.setGhiChu(blankToNull(req.getGhiChu()));
        return lh;
    }

    private LopHocResponse toResponse(LopHoc lh, int soHocSinhHienTai) {
        return new LopHocResponse(
                lh.getMaLop(),
                lh.getTenLop(),
                lh.getMaGiangVien(),
                lh.getSoHocSinh() != null ? lh.getSoHocSinh() : 0,
                lh.getLoaiLop() != null ? lh.getLoaiLop() : false,
                lh.getGhiChu(),
                lh.getAnhLop() != null && lh.getAnhLop().length > 0, // hasAnh
                soHocSinhHienTai
        );
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
