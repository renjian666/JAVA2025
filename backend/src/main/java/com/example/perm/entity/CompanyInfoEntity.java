package com.example.perm.entity;

import com.example.perm.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity
@Table(name = "crm_company_info")
public class CompanyInfoEntity extends BaseEntity {
    @Column(name = "title", nullable = false, length = 128)
    private String title;

    @Column(name = "info_type", nullable = false, length = 32)
    private String infoType;

    @Lob
    @Column(name = "content")
    private String content;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getInfoType() { return infoType; }
    public void setInfoType(String infoType) { this.infoType = infoType; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
