package demo.sec.db;

public record Invoice(int id, String customer, String memo, String amount, String status, int ownerId) {}
