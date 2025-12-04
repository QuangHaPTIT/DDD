package com.custom.OrderService.order.application.model.draftorder;

import java.math.BigDecimal;
import java.util.List;

public class Combo {
    private int productId;
    private int variant;
    private String unit;
    private String itemUnit;
    private BigDecimal price;
    private List<Combo> comboItems;
}
