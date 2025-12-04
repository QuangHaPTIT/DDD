package com.custom.OrderService.order.domain.fulfillmentorder.model;

import com.custom.OrderService.ddd.AggregateRoot;
import com.custom.OrderService.order.domain.fulfillment.FulfillmentId;
import com.custom.OrderService.order.domain.fulfillmentorder.persistence.FulfillmentOrderIdGenerator;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

@Slf4j
@Getter
@Entity
@Table(name = "fulfillment_orders")
@NoArgsConstructor
public class FulfillmentOrder extends AggregateRoot<FulfillmentOrder> {
    @Transient
    @Setter
    private FulfillmentOrderIdGenerator idGenerator;

    @EmbeddedId
    private FulfillmentId id;

    @Positive
    private int orderId;

    @Positive
    private int assignedLocationId;

    @Enumerated(value = EnumType.STRING)
    private ExpectedDeliveryMethod expectedDeliveryMethod;

    private boolean requireShipping;

    @Enumerated(value = EnumType.STRING)
    private InventoryBehavior inventoryBehavior;

    @NotNull
    @Enumerated(value = EnumType.STRING)
    private FulfillmentOrderStatus status;

    @NotNull
    @Enumerated(value = EnumType.STRING)
    private FulfillmentOrderRequestStatus requestStatus;

    @Valid
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "name", column = @Column(name = "assignedLocationName")),
            @AttributeOverride(name = "phone", column = @Column(name = "assignedLocationPhone")),
            @AttributeOverride(name = "email", column = @Column(name = "assignedLocationEmail")),
            @AttributeOverride(name = "address1", column = @Column(name = "assignedLocationAddress1")),
            @AttributeOverride(name = "address2", column = @Column(name = "assignedLocationAddress2")),
            @AttributeOverride(name = "ward", column = @Column(name = "assignedLocationWard")),
            @AttributeOverride(name = "wardCode", column = @Column(name = "assignedLocationWardCode")),
            @AttributeOverride(name = "district", column = @Column(name = "assignedLocationDistrict")),
            @AttributeOverride(name = "districtCode", column = @Column(name = "assignedLocationDistrictCode")),
            @AttributeOverride(name = "province", column = @Column(name = "assignedLocationProvince")),
            @AttributeOverride(name = "provinceCode", column = @Column(name = "assignedLocationProvinceCode")),
            @AttributeOverride(name = "city", column = @Column(name = "assignedLocationCity")),
            @AttributeOverride(name = "country", column = @Column(name = "assignedLocationCountry")),
            @AttributeOverride(name = "countryCode", column = @Column(name = "countryCode")),
            @AttributeOverride(name = "zip", column = @Column(name = "assignedLocationZip"))
    })
    private AssignedLocation assignedLocation;



    public enum FulfillmentOrderRequestStatus{
        unsubmitted,
        submitted,
        accepted,
        rejected,
        cancellation_requested,
        cancellation_accepted,
        cancellation_rejected,
        closed
    }

    public enum FulfillmentOrderStatus {
        open, // mở, sẵn sàn fulfill
        in_process, // đang fulfill 1 phần
        cancelled, // đã hủy
        scheduled, // đã lên lịch fulfill
        on_hold, // tạm dừng,
        incomplete, // không đủ hàng
        closed // đã fulfill xong
    }

    public enum InventoryBehavior {
        bypass, // bỏ qua kiểm tra tồn kho
        decrement_ignoring_policy, // trừ tồn kho, bỏ qua policy
        decrement_obeying_policy, // trừ tồn kho, tuân theo policy
        decrement_obeying_policy_in_specify_location // trừ tồn kho tại location cụ thể
    }

    public enum ExpectedDeliveryMethod {
        none,  // không vận chuyển
        retail, // Bán tại cửa hàng bán lẻ
        pick_up, // nhận tại cửa hàng (mua online, nhận offline)
        external_service, // đối tác vận chuyển tích hợp
        external_shipper // đối tác vận chuyển nước ngoài
    }
}
