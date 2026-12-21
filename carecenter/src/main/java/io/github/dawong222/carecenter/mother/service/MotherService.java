package io.github.dawong222.carecenter.mother.service;

import io.github.dawong222.carecenter.global.exception.NotFoundException;
import io.github.dawong222.carecenter.mother.domain.Mother;
import io.github.dawong222.carecenter.mother.dto.MotherCreateRequest;
import io.github.dawong222.carecenter.mother.dto.MotherResponse;
import io.github.dawong222.carecenter.mother.repository.MotherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MotherService {

    private final MotherRepository motherRepository;

    @Transactional
    public MotherResponse create(MotherCreateRequest request) {
        Mother mother = Mother.builder()
                .name(request.name())
                .phone(request.phone())
                .address(request.address())
                .birthDate(request.birthDate())
                .build();
        return MotherResponse.from(motherRepository.save(mother));
    }

    public List<MotherResponse> findAll() {
        return motherRepository.findAll().stream()
                .map(MotherResponse::from)
                .toList();
    }

    public MotherResponse findById(Long id) {
        return MotherResponse.from(findMotherById(id));
    }

    public Mother findMotherById(Long id) {
        return motherRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("산모를 찾을 수 없습니다. id=" + id));
    }
}
