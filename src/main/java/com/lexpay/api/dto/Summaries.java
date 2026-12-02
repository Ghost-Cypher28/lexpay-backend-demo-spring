package com.lexpay.api.dto;

public final class Summaries {

    private Summaries() {
    }

    public record LawFirmSummary(Long id, String name) {
    }

    public record ClientSummary(Long id, String clientCode, String clientName, String email, String phoneNumber) {
    }

    public record LawyerSummary(Long id, String name, String email, String phone) {
    }

    public record ClientTypeSummary(Long id, String name) {
    }

    public record LawFirmOption(Long id, String name) {
    }

    public record BillOption(Long id, String caseNumber, String caseTitle, Long lawFirmId) {
    }
}
