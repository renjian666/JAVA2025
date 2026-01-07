package com.example.perm.entity;

import com.example.perm.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "crm_contract_basic")
public class ContractBasicEntity extends BaseEntity {
    @Column(name = "code", length = 64)
    private String code;

    @Column(name = "name", length = 128)
    private String name;

    @Column(name = "customer_name", length = 128)
    private String customerName;

    @Column(name = "sign_date")
    private LocalDate signDate;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Column(name = "total_price", length = 64)
    private String totalPrice;

    @Column(name = "remark", length = 512)
    private String remark;

    @Lob
    @Column(name = "info_json")
    private String infoJson;

    @Lob
    @Column(name = "items_json")
    private String itemsJson;

    @Lob
    @Column(name = "payment_stages_json")
    private String paymentStagesJson;

    @Lob
    @Column(name = "approval_json")
    private String approvalJson;

    @Lob
    @Column(name = "flow_status_json")
    private String flowStatusJson;

    @Lob
    @Column(name = "progress_json")
    private String progressJson;

    @Lob
    @Column(name = "attachments_json")
    private String attachmentsJson;

    @Lob
    @Column(name = "ratios_json")
    private String ratiosJson;

    @Lob
    @Column(name = "handler_json")
    private String handlerJson;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public LocalDate getSignDate() { return signDate; }
    public void setSignDate(LocalDate signDate) { this.signDate = signDate; }
    public LocalDate getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(LocalDate deliveryDate) { this.deliveryDate = deliveryDate; }
    public String getTotalPrice() { return totalPrice; }
    public void setTotalPrice(String totalPrice) { this.totalPrice = totalPrice; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getInfoJson() { return infoJson; }
    public void setInfoJson(String infoJson) { this.infoJson = infoJson; }
    public String getItemsJson() { return itemsJson; }
    public void setItemsJson(String itemsJson) { this.itemsJson = itemsJson; }
    public String getPaymentStagesJson() { return paymentStagesJson; }
    public void setPaymentStagesJson(String paymentStagesJson) { this.paymentStagesJson = paymentStagesJson; }
    public String getApprovalJson() { return approvalJson; }
    public void setApprovalJson(String approvalJson) { this.approvalJson = approvalJson; }
    public String getFlowStatusJson() { return flowStatusJson; }
    public void setFlowStatusJson(String flowStatusJson) { this.flowStatusJson = flowStatusJson; }
    public String getProgressJson() { return progressJson; }
    public void setProgressJson(String progressJson) { this.progressJson = progressJson; }
    public String getAttachmentsJson() { return attachmentsJson; }
    public void setAttachmentsJson(String attachmentsJson) { this.attachmentsJson = attachmentsJson; }
    public String getRatiosJson() { return ratiosJson; }
    public void setRatiosJson(String ratiosJson) { this.ratiosJson = ratiosJson; }
    public String getHandlerJson() { return handlerJson; }
    public void setHandlerJson(String handlerJson) { this.handlerJson = handlerJson; }
}
