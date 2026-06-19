package com.example.cyberstudent.service;

import com.example.cyberstudent.exception.FieldValidationException;

import com.example.cyberstudent.dto.request.GiaoVienRequest;
import com.example.cyberstudent.dto.response.GiaoVienResponse;
import com.example.cyberstudent.dto.response.PageResponse;
import com.example.cyberstudent.entity.GiaoVien;
import com.example.cyberstudent.exception.ResourceNotFoundException;
import com.example.cyberstudent.repository.GiaoVienRepository;
import com.example.cyberstudent.repository.GiaoVienSpec;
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
public class GiaoVienService {

    private final GiaoVienRepository repository;


    public PageResponse<GiaoVien> getPage(String keyword, Integer tuoiMin, Integer tuoiMax, int page, int size) {
        Page<GiaoVien> result = repository.findAll(
                GiaoVienSpec.filter(keyword, tuoiMin, tuoiMax),
                PageRequest.of(page, size, Sort.by("maGv"))
        );
        return new PageResponse<>(result.getContent(), page, size, result.getTotalElements());
    }
    public Optional<GiaoVien> getById(String maGv) {
        return repository.findById(maGv);
    }

    public List<GiaoVienResponse> getGiaoVienCoTu2LopTroLen() {
        return repository.findGiaoVienCoTu2LopTroLen();
    }

    @Transactional
    public GiaoVien create(GiaoVienRequest req) {
        String maGv = req.getMaGv().trim();
        if (repository.existsById(maGv)) {
            throw new FieldValidationException("maGv", "Mã giáo viên '" + maGv + "' đã tồn tại");
        }
        GiaoVien gv = new GiaoVien();
        gv.setMaGv(maGv);
        gv.setTenGv(req.getTenGv().trim());
        gv.setTuoi(req.getTuoi());
        gv.setGhiChu(req.getGhiChu() != null ? req.getGhiChu().trim() : null);
        gv.setNgayVaoLam(req.getNgayVaoLam());
        return repository.save(gv);
    }
    @Transactional
    public GiaoVien update(String maGv, GiaoVienRequest req) {
        GiaoVien existing = repository.findById(maGv)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giáo viên: " + maGv));
        existing.setTenGv(req.getTenGv().trim());
        existing.setTuoi(req.getTuoi());
        existing.setGhiChu(req.getGhiChu() != null ? req.getGhiChu().trim() : null);
        existing.setNgayVaoLam(req.getNgayVaoLam());
        return repository.save(existing);
    }
    @Transactional
    public void delete(String maGv) {
        if (!repository.existsById(maGv)) {
            throw new ResourceNotFoundException("Không tìm thấy giáo viên: " + maGv);
        }
        repository.deleteById(maGv);
    }
}
