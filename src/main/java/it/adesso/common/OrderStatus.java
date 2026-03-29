package it.adesso.common;

public enum OrderStatus {
  CREATED("Created"),
  IN_PROGRESS("In progress"),
  READY("Ready");

  private final String status;

  OrderStatus(final String newStatus) {
    status = newStatus;
  }

  public String getStatus() {
    return status;
  }
}
