package com.lexpay.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lexpay.api.entity.Bill;
import com.lexpay.api.entity.CalendarEvent;
import com.lexpay.api.entity.Client;
import com.lexpay.api.entity.ClientType;
import com.lexpay.api.entity.LawFirm;
import com.lexpay.api.entity.Lawyer;
import com.lexpay.api.entity.SubTask;
import com.lexpay.api.entity.Task;
import com.lexpay.api.entity.TaskScale;
import com.lexpay.api.entity.Transaction;
import com.lexpay.api.entity.User;
import com.lexpay.api.dto.BillDtos.BillResponse;
import com.lexpay.api.dto.BillDtos.BillSummary;
import com.lexpay.api.dto.BillDtos.TaskResponse;
import com.lexpay.api.dto.CalendarDtos.EventResponse;
import com.lexpay.api.dto.ClientDtos.ClientResponse;
import com.lexpay.api.dto.ClientTypeDtos.ClientTypeResponse;
import com.lexpay.api.dto.LawFirmDtos.LawFirmResponse;
import com.lexpay.api.dto.LawyerDtos.LawyerResponse;
import com.lexpay.api.dto.Summaries.ClientSummary;
import com.lexpay.api.dto.Summaries.ClientTypeSummary;
import com.lexpay.api.dto.Summaries.LawFirmSummary;
import com.lexpay.api.dto.Summaries.LawyerSummary;
import com.lexpay.api.dto.TaskScaleDtos.SubTaskResponse;
import com.lexpay.api.dto.TaskScaleDtos.TaskScaleResponse;
import com.lexpay.api.dto.TransactionDtos.TransactionResponse;
import com.lexpay.api.dto.UserDtos.UserResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DtoMapper {

    private final ObjectMapper objectMapper;

    public DtoMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public UserResponse toUser(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.fullName(),
                user.getGender(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getAddress(),
                user.getNumber(),
                user.getCity(),
                user.getZip(),
                user.getLawFirmId(),
                user.getLawFirm() != null ? user.getLawFirm().getName() : null,
                user.isSuperAdmin(),
                user.hasVerifiedEmail(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public LawFirmResponse toLawFirm(LawFirm firm, long userCount) {
        return new LawFirmResponse(
                firm.getId(),
                firm.getName(),
                firm.getEmail(),
                firm.getPhone(),
                firm.getAddress(),
                firm.getCity(),
                firm.getZip(),
                firm.getStatus(),
                userCount,
                firm.getCreatedAt(),
                firm.getUpdatedAt()
        );
    }

    public LawFirmSummary toLawFirmSummary(LawFirm firm) {
        return firm == null ? null : new LawFirmSummary(firm.getId(), firm.getName());
    }

    public LawyerResponse toLawyer(Lawyer lawyer) {
        return new LawyerResponse(
                lawyer.getId(),
                lawyer.getName(),
                lawyer.getExperienceLevel(),
                lawyer.getEmail(),
                lawyer.getAddress(),
                lawyer.getPhone(),
                readSpecialization(lawyer.getSpecialization()),
                lawyer.getStatus(),
                lawyer.getLawFirmId(),
                lawyer.getCreatedAt(),
                lawyer.getUpdatedAt()
        );
    }

    public LawyerSummary toLawyerSummary(Lawyer lawyer) {
        return lawyer == null ? null : new LawyerSummary(
                lawyer.getId(), lawyer.getName(), lawyer.getEmail(), lawyer.getPhone());
    }

    public ClientTypeResponse toClientType(ClientType type, long clientCount) {
        return new ClientTypeResponse(type.getId(), type.getName(), type.getDescription(), clientCount);
    }

    public ClientTypeSummary toClientTypeSummary(ClientType type) {
        return type == null ? null : new ClientTypeSummary(type.getId(), type.getName());
    }

    public ClientResponse toClient(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getClientCode(),
                client.getClientName(),
                client.getEmail(),
                client.getPhoneNumber(),
                client.getAddress(),
                client.getStatus(),
                client.getLawFirmId(),
                client.getLawFirm() != null ? client.getLawFirm().getName() : null,
                toClientTypeSummary(client.getClientType()),
                client.getCreatedAt(),
                client.getUpdatedAt()
        );
    }

    public ClientSummary toClientSummary(Client client) {
        return client == null ? null : new ClientSummary(
                client.getId(), client.getClientCode(), client.getClientName(), client.getEmail(),
                client.getPhoneNumber());
    }

    public BillResponse toBill(Bill bill, List<Task> tasks) {
        return new BillResponse(
                bill.getId(),
                bill.getUuid(),
                bill.getLawFirmId(),
                bill.getLawFirm() != null ? bill.getLawFirm().getName() : null,
                toClientSummary(bill.getClient()),
                bill.getCaseTitle(),
                bill.getCaseNumber(),
                bill.getCaseParties(),
                bill.getStatus(),
                bill.isOverdue(),
                toLawyerSummary(bill.getAssignedLawyer()),
                bill.getBillDate(),
                bill.getDueDate(),
                bill.getSubtotal(),
                bill.getTax(),
                bill.getTotal(),
                tasks == null ? List.of() : tasks.stream().map(this::toTask).toList(),
                bill.getCreatedAt(),
                bill.getUpdatedAt()
        );
    }

    public BillSummary toBillSummary(Bill bill) {
        return new BillSummary(
                bill.getId(),
                bill.getUuid(),
                bill.getCaseNumber(),
                bill.getCaseTitle(),
                bill.getClient() != null ? bill.getClient().getClientName() : null,
                bill.getStatus(),
                bill.isOverdue(),
                bill.getBillDate(),
                bill.getDueDate(),
                bill.getTotal(),
                bill.getCreatedAt()
        );
    }

    public TaskResponse toTask(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getUuid(),
                task.getLawyer() != null ? task.getLawyer().getId() : null,
                task.getLawyer() != null ? task.getLawyer().getName() : null,
                task.getTaskScale() != null ? task.getTaskScale().getId() : null,
                task.getScaleHead(),
                task.getSubTask() != null ? task.getSubTask().getId() : null,
                task.getSubTaskCode(),
                task.getTaskName(),
                task.getHours(),
                task.getHourlyRate(),
                task.getAmount(),
                task.getDatePerformed(),
                task.getAdditionalDescription()
        );
    }

    public TransactionResponse toTransaction(Transaction transaction) {
        Bill bill = transaction.getBill();
        return new TransactionResponse(
                transaction.getId(),
                transaction.getUuid(),
                transaction.getTransactionRef(),
                bill != null ? bill.getId() : null,
                bill != null ? bill.getCaseNumber() : null,
                bill != null ? bill.getCaseTitle() : null,
                transaction.getAmountPaid(),
                transaction.getPaymentDate(),
                transaction.getPaymentMethod(),
                transaction.getNotes(),
                transaction.getStatus(),
                transaction.getLawFirmId(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt()
        );
    }

    public EventResponse toEvent(CalendarEvent event) {
        return new EventResponse(
                event.getId(),
                event.getEventTitle(),
                event.getStartDate(),
                event.getEndDate(),
                event.getEventColor(),
                event.getDescription(),
                event.getCaseNumber() != null ? event.getCaseNumber()
                        : event.getBill() != null ? event.getBill().getCaseNumber() : null,
                event.getBill() != null ? event.getBill().getId() : null,
                event.getLawFirmId(),
                event.getLawFirm() != null ? event.getLawFirm().getName() : null
        );
    }

    public TaskScaleResponse toTaskScale(TaskScale scale, List<SubTask> subTasks) {
        return new TaskScaleResponse(
                scale.getId(),
                scale.getCode(),
                scale.getName(),
                scale.getSortOrder(),
                subTasks == null ? List.of() : subTasks.stream().map(this::toSubTask).toList()
        );
    }

    public SubTaskResponse toSubTask(SubTask subTask) {
        return new SubTaskResponse(
                subTask.getId(),
                subTask.getCode(),
                subTask.getDescription(),
                subTask.getDefaultHourlyRate(),
                subTask.getSortOrder()
        );
    }

    public List<String> readSpecialization(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (JsonProcessingException e) {
            return List.of(json);
        }
    }

    public String writeSpecialization(List<String> values) {
        try {
            return objectMapper.writeValueAsString(values == null ? List.of() : values);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Unable to serialize specialization", e);
        }
    }
}
