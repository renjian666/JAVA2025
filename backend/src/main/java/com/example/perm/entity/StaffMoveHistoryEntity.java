package com.example.perm.entity;

import com.example.perm.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "crm_staff_move_history")
public class StaffMoveHistoryEntity extends BaseEntity {
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "from_area_option_id")
    private OptionEntity fromAreaOption;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "to_area_option_id")
    private OptionEntity toAreaOption;

    @Column(name = "remark", length = 512)
    private String remark;

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public OptionEntity getFromAreaOption() {
        return fromAreaOption;
    }

    public void setFromAreaOption(OptionEntity fromAreaOption) {
        this.fromAreaOption = fromAreaOption;
    }

    public OptionEntity getToAreaOption() {
        return toAreaOption;
    }

    public void setToAreaOption(OptionEntity toAreaOption) {
        this.toAreaOption = toAreaOption;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}

