package com.example.perm.dto;

import java.util.List;
import java.util.Map;

public class ContractDtos {
    public static class ContractRecord {
        public String id;
        public String code;
        public String name;
        public String customerName;
        public String signDate;
        public String deliveryDate;
        public String totalPrice;
        public String remark;
        public Map<String, Object> info;
        public List<Map<String, Object>> items;
        public List<Map<String, Object>> paymentStages;
        public Map<String, Object> approval;
        public List<Map<String, Object>> flowStatus;
        public Map<String, Object> progress;
        public List<String> attachments;
        public List<Map<String, Object>> ratios;
        public Map<String, Object> handler;
    }

    public static class DeleteRequest {
        public List<String> ids;
    }
}
