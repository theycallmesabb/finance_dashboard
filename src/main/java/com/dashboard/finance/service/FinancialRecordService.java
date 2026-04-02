package com.dashboard.finance.service;

import com.dashboard.finance.dto.RecordDto;
import com.dashboard.finance.entity.FinancialRecord;
import com.dashboard.finance.entity.User;
import com.dashboard.finance.repository.FinancialRecordRepository;
import com.dashboard.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    @Transactional
    public RecordDto createRecord(String username, RecordDto recordDto) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        FinancialRecord record = FinancialRecord.builder()
                .user(user)
                .amount(recordDto.getAmount())
                .type(recordDto.getType())
                .category(recordDto.getCategory())
                .date(recordDto.getDate())
                .notes(recordDto.getNotes())
                .build();

        FinancialRecord saved = recordRepository.save(record);
        return mapToDto(saved);
    }

    public Page<RecordDto> getFilteredRecords(String username, LocalDate startDate, LocalDate endDate, 
                                              String category, FinancialRecord.RecordType type, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return recordRepository.findFilteredRecords(user.getId(), startDate, endDate, category, type, pageable)
                .map(this::mapToDto);
    }

    public RecordDto getRecordById(String username, Long id) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        if (!record.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Unauthorized access to record");
        }

        return mapToDto(record);
    }

    @Transactional
    public RecordDto updateRecord(String username, Long id, RecordDto recordDto) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        if (!record.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Unauthorized access to record");
        }

        record.setAmount(recordDto.getAmount());
        record.setType(recordDto.getType());
        record.setCategory(recordDto.getCategory());
        record.setDate(recordDto.getDate());
        record.setNotes(recordDto.getNotes());

        return mapToDto(recordRepository.save(record));
    }

    @Transactional
    public void deleteRecord(String username, Long id) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        if (!record.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Unauthorized access to record");
        }

        recordRepository.delete(record);
    }

    private RecordDto mapToDto(FinancialRecord record) {
        return RecordDto.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType())
                .category(record.getCategory())
                .date(record.getDate())
                .notes(record.getNotes())
                .build();
    }
}
