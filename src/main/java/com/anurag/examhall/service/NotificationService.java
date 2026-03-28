package com.anurag.examhall.service;

import com.anurag.examhall.dto.NotificationDTO;
import com.anurag.examhall.model.Notification;
import com.anurag.examhall.model.Student;
import com.anurag.examhall.repository.NotificationRepository;
import com.anurag.examhall.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class NotificationService {

    @Autowired private NotificationRepository notifRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private TwilioSmsService smsService;

    public Notification sendNotification(NotificationDTO dto) {
        String target;
        Notification.NotificationType type;

        if (dto.getType() == Notification.NotificationType.ALL_BRANCH) {
            target = "ALL";
            type = Notification.NotificationType.ALL_BRANCH;
        } else if (dto.getType() == Notification.NotificationType.BRANCH_SPECIFIC) {
            target = dto.getBranch();
            type = Notification.NotificationType.BRANCH_SPECIFIC;
        } else {
            target = String.join(",", dto.getRollNumbers());
            type = Notification.NotificationType.SPECIFIC_STUDENTS;
        }

        Notification n = Notification.builder()
            .message(dto.getMessage())
            .date(dto.getDate() != null ? dto.getDate() : LocalDate.now())
            .time(dto.getTime() != null ? dto.getTime() : LocalTime.now())
            .target(target)
            .type(type)
            .build();
        notifRepo.save(n);

        if (dto.isSendSms()) {
            sendSmsToTargets(dto, n.getMessage());
        }
        return n;
    }

    private void sendSmsToTargets(NotificationDTO dto, String message) {
        List<Student> students;
        if (dto.getType() == Notification.NotificationType.ALL_BRANCH) {
            students = studentRepo.findAll();
        } else if (dto.getType() == Notification.NotificationType.BRANCH_SPECIFIC) {
            students = studentRepo.findByBranch(Student.Branch.valueOf(dto.getBranch()));
        } else {
            students = studentRepo.findByRollNumberIn(dto.getRollNumbers());
        }
        students.forEach(s -> smsService.sendSms(s.getPhone(),
            "[AU Exam Hall] " + message));
    }

    public List<Notification> getAllNotifications() {
        return notifRepo.findAll();
    }

    public List<Notification> getNotificationsForStudent(String rollNumber) {
        Student s = studentRepo.findByRollNumber(rollNumber)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        return notifRepo.findNotificationsForStudent(rollNumber, s.getBranch().name());
    }
}
