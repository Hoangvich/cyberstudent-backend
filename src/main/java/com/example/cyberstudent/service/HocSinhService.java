package com.example.cyberstudent.service;

import com.example.cyberstudent.dto.request.HocSinhRequest;
import com.example.cyberstudent.dto.response.DSLop;
import com.example.cyberstudent.dto.response.HocSinhResponse;
import com.example.cyberstudent.dto.response.PageResponse;
import com.example.cyberstudent.entity.HocSinh;
import com.example.cyberstudent.exception.FieldValidationException;
import com.example.cyberstudent.exception.ResourceNotFoundException;
import com.example.cyberstudent.repository.HocSinhRepository;
import com.example.cyberstudent.repository.HocSinhSpec;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HocSinhService {

    private final HocSinhRepository repository;
    public PageResponse<HocSinh> getPage(String keyword, String maLop, int page, int size) {
        Page<HocSinh> result = repository.findAll(
                HocSinhSpec.filter(keyword, maLop),
                PageRequest.of(page, size, Sort.by("maHs"))
        );
        return new PageResponse<>(result.getContent(), page, size, result.getTotalElements());
    }

    public PageResponse<HocSinhResponse> getAllHocSinhWithDetails(String keyword, int page, int size) {
        List<HocSinhResponse> all = repository.findAllHocSinhWithDetails();
        List<HocSinhResponse> filtered = (keyword == null || keyword.isBlank())
                ? all
                : all.stream()
                    .filter(hs -> hs.getTenHs().toLowerCase().contains(keyword.trim().toLowerCase())
                               || hs.getMaHs().toLowerCase().contains(keyword.trim().toLowerCase()))
                    .toList();

        int total = filtered.size();
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, total);
        List<HocSinhResponse> pageContent = (fromIndex < total) ? filtered.subList(fromIndex, toIndex) : List.of();

        return new PageResponse<>(pageContent, page, size, total);
    }
    public PageResponse<DSLop> getDSLop(String maLop, int page, int size) {
        List<DSLop> all = repository.findDSLopOrdered().stream()
                .map(row -> new DSLop(row.getMaLop(), row.getTenHs(), row.getTenLop()))
                .toList();
        List<DSLop> filtered = (maLop == null || maLop.isBlank())
                ? all
                : all.stream().filter(d -> maLop.trim().equalsIgnoreCase(d.getMaLop())).toList();

        int total     = filtered.size();
        int fromIndex = page * size;
        int toIndex   = Math.min(fromIndex + size, total);
        List<DSLop> pageContent = (fromIndex < total) ? filtered.subList(fromIndex, toIndex) : List.of();

        return new PageResponse<>(pageContent, page, size, total);
    }


    public Optional<HocSinh> getById(String maHs) {
        return repository.findById(maHs);
    }

    @Transactional
    public HocSinh create(HocSinhRequest req) {
        String maHs = req.getMaHs().trim();
        if (repository.existsById(maHs)) {
            throw new FieldValidationException("maHs", "Mã học sinh '" + maHs + "' đã tồn tại");
        }
        HocSinh hs = new HocSinh();
        hs.setMaHs(maHs);
        hs.setTenHs(req.getTenHs().trim());
        hs.setMaLop(req.getMaLop() != null ? req.getMaLop().trim() : null);
        hs.setGhiChu(req.getGhiChu() != null ? req.getGhiChu().trim() : null);
        hs.setNgaySinh(req.getNgaySinh());
        return repository.save(hs);
    }

    @Transactional
    public HocSinh update(String maHs, HocSinhRequest req) {
        HocSinh existing = repository.findById(maHs)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy học sinh: " + maHs));
        existing.setTenHs(req.getTenHs().trim());
        existing.setMaLop(req.getMaLop() != null ? req.getMaLop().trim() : null);
        existing.setGhiChu(req.getGhiChu() != null ? req.getGhiChu().trim() : null);
        existing.setNgaySinh(req.getNgaySinh());
        return repository.save(existing);
    }

    @Transactional
    public void delete(String maHs) {
        if (!repository.existsById(maHs)) {
            throw new ResourceNotFoundException("Không tìm thấy học sinh: " + maHs);
        }
        repository.deleteById(maHs);
    }
}
