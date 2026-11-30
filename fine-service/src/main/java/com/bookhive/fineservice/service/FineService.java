package com.bookhive.fineservice.service;

import com.bookhive.fineservice.dto.FineRequest;
import com.bookhive.fineservice.dto.PaymentRequest;
import com.bookhive.fineservice.model.Fine;
import com.bookhive.fineservice.repository.FineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class FineService {

    private final FineRepository fineRepository;

    @Autowired
    public FineService(FineRepository fineRepository) {
        this.fineRepository = fineRepository;
    }

    @Transactional(readOnly = true)
    public List<Fine> getAllFines() {
        return fineRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Fine getFineById(Long id) {
        return fineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Fine record not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Fine> getFinesByUserId(Long userId) {
        return fineRepository.findByUserId(userId);
    }

    @Transactional
    public Fine createFine(FineRequest request) {
        if (request.getAmount() == null || !Double.isFinite(request.getAmount()) || request.getAmount() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fine amount must be a positive finite number");
        }
        return fineRepository.findFirstByBorrowIdOrderByFineIdAsc(request.getBorrowId())
                .orElseGet(() -> {
                    Fine fine = Fine.builder()
                            .borrowId(request.getBorrowId())
                            .userId(request.getUserId())
                            .userName(request.getUserName())
                            .bookTitle(request.getBookTitle())
                            .amount(request.getAmount())
                            .status(Fine.FineStatus.UNPAID)
                            .createdAt(LocalDateTime.now())
                            .daysLate(request.getDaysLate())
                            .ratePerDay(request.getRatePerDay())
                            .reason(request.getReason())
                            .build();
                    return fineRepository.save(fine);
                });
    }

    @Transactional
    public Fine payFine(Long id, PaymentRequest request) {
        Fine fine = getFineById(id);
        if (fine.getStatus() == Fine.FineStatus.PAID) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Fine has already been settled");
        }
        PaymentRequest paymentRequest = request != null ? request : new PaymentRequest();

        fine.setStatus(Fine.FineStatus.PAID);
        fine.setPaidAt(LocalDateTime.now());
        fine.setPaymentMethod(paymentRequest.getPaymentMethod() != null ? paymentRequest.getPaymentMethod() : "Online Payment");
        fine.setTransactionId(paymentRequest.getTransactionId() != null ? paymentRequest.getTransactionId() : "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        fine.setReceiptNo("REC-" + System.currentTimeMillis());

        return fineRepository.save(fine);
    }
}