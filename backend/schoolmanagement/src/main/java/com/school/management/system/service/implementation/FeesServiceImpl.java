package com.school.management.system.service.implementation;

import com.school.management.system.entity.Fees;
import com.school.management.system.entity.Student;
import com.school.management.system.repository.FeesRepository;
import com.school.management.system.repository.StudentRepository;
import com.school.management.system.service.EmailService;
import com.school.management.system.service.FeesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FeesServiceImpl implements FeesService {

    @Autowired
    private FeesRepository feesRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private EmailService emailService;

    @Override
    public Fees processFeePayment(Long feeId, double amountPaid) {
        Fees fee = feesRepository.findById(feeId).orElseThrow(() -> new RuntimeException("Fee record not found"));
        
        fee.setAmountPaid(fee.getAmountPaid() + amountPaid);
        fee.setBalanceAmount(fee.getTotalAmount() - fee.getAmountPaid());

        if (fee.getBalanceAmount() <= 0) {
            fee.setStatus(Fees.FeeStatus.PAID);
            fee.setBalanceAmount(0);
        } else {
            fee.setStatus(Fees.FeeStatus.PARTIAL);
        }
        
        return feesRepository.save(fee);
    }

    @Override
    public void sendFeeReminder(Long studentId) {
        Student student = studentRepository.findById(studentId).orElseThrow(() -> new RuntimeException("Student not found"));
        String parentEmail = student.getParent().getEmail();
        String subject = "Gentle Reminder: School Fee Payment Due";
        String text = "Dear " + student.getParent().getName() + ",\n\nThis is a friendly reminder that the school fee for " + student.getFirstName() + " is due. Please complete the payment at your earliest convenience.\n\nThank you,\nSchool Administration";
        emailService.sendSimpleMessage(parentEmail, subject, text);
    }
}