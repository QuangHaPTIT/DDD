package com.custom.OrderService.order.application.service.draftorder;

import com.custom.OrderService.order.application.model.draftorder.TaxSetting;

import java.util.Set;

public interface TaxHelper {
    TaxSetting getTaxSetting(int storeId, String countryCode, Set<Integer> productIds, boolean includeShipping);
}
