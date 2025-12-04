package com.custom.OrderService.order.application.model.draftorder;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ComboFilter {
    private List<Integer> variantIds;
}
