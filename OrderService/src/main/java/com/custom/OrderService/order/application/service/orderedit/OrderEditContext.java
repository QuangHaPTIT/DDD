package com.custom.OrderService.order.application.service.orderedit;

import com.custom.OrderService.order.application.model.draftorder.TaxSetting;
import com.custom.OrderService.order.application.model.orderedit.request.OrderEditRequest;
import com.custom.OrderService.order.application.service.draftorder.TaxHelper;
import com.custom.OrderService.order.application.service.orderedit.client.AdminClient;
import com.custom.OrderService.order.application.service.orderedit.client.location.Location;
import com.custom.OrderService.order.application.service.orderedit.client.location.LocationFilter;
import com.custom.OrderService.order.application.utils.NumberUtils;
import com.custom.OrderService.order.application.utils.OrderEditUtils;
import com.custom.OrderService.order.domain.edit.model.OrderEdit;
import com.custom.OrderService.order.domain.edit.model.OrderEditId;
import com.custom.OrderService.order.domain.edit.persistence.OrderEditRepository;
import com.custom.OrderService.order.domain.order.model.Order;
import com.custom.OrderService.order.domain.order.model.OrderId;
import com.custom.OrderService.order.domain.order.persistence.OrderRepository;
import com.custom.OrderService.order.infrastructure.configuration.exception.ConstrainViolationException;
import com.custom.OrderService.order.infrastructure.data.dao.ProductDao;
import com.custom.OrderService.order.infrastructure.data.dto.ProductDto;
import com.custom.OrderService.order.infrastructure.data.dto.VariantDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEditContext {

    private final AdminClient adminClient;
    private final ProductDao productDao;
    private final OrderRepository orderRepository;
    private final OrderEditRepository orderEditRepository;

    private final TaxHelper taxHelper;

    private OrderEdit fetchOrderEdit(OrderEditId orderEditId) {
        var orderEdit = this.orderEditRepository.findById(orderEditId);
        if (orderEdit == null) {
            throw new ConstrainViolationException("order_edit", "not found with id = " + orderEditId);
        }
        if (orderEdit.isCommitted()) {
            throw new ConstrainViolationException("order_edit", "committed order edit can't edit");
        }
        return orderEdit;
    }

    private Order fetchOrder(int storeId, int orderId) {
        var order = this.orderRepository.findById(new OrderId(storeId, orderId));
        if (order == null) {
            throw new ConstrainViolationException(
                    "order",
                    "Order not found with id = " + orderId);
        }
        if (order.getCancelledOn() != null) {
            throw new ConstrainViolationException(
                    "order",
                    "Cancelled Order can't edit"
            );
        }
        return order;
    }

    public AddVariantsContext createContext(OrderEditId orderEditId, List<OrderEditRequest.AddVariant> requests) {
        return new AddVariantsContextImpl(orderEditId, requests);
    }


    public interface AddCustomItemContext extends NeedTax, BaseContext<OrderEditRequest.AddCustomItem> {
        Location getLocation();
    }



    private final class AddCustomItemContextImpl extends AbstractContext<OrderEditRequest.AddCustomItem> implements AddCustomItemContext {

        private final TaxContext taxContext;
        private final Location location;

        public AddCustomItemContextImpl(OrderEditId orderEditId, OrderEditRequest.AddCustomItem request) {
            super(orderEditId, request);

            this.location = fetchLocation();

            if (!request.isTaxable()) {
                taxContext = new TaxContext();
                return;
            }

            taxContext = needTaxes(Set.of());
        }

        private Location fetchLocation() {
            boolean includeDefaultLocation = request().getLocationId() == null;
            var locations = this.needLocations(
              includeDefaultLocation ? List.of() : List.of(request().getLocationId()),
              includeDefaultLocation
            );

            return locations.get(request().getLocationId());
        }

        @Override
        public Location getLocation() {
            return null;
        }

        @Override
        public TaxContext taxContext() {
            return this.taxContext;
        }
    }


    public interface AddVariantsContext extends BaseContext<List<OrderEditRequest.AddVariant>>, NeedTax {
        VariantDto getVariantById(int variantId);

        ProductDto getProductById(int productId);

        Location getLocationById(Integer locationId);
    }

    private final class AddVariantsContextImpl extends AbstractContext<List<OrderEditRequest.AddVariant>> implements AddVariantsContext{
        private final Map<Integer, VariantDto> variants;
        private final Map<Integer, ProductDto> products;
        private final Map<Integer, Location> locations;
        private TaxContext taxContext;

        public AddVariantsContextImpl(OrderEditId orderEditId, List<OrderEditRequest.AddVariant> requests) {
            super(orderEditId, requests);

            var variantInfo = this.fetchVariantInfo(requests);
            this.variants = variantInfo.variants;
            this.products = variantInfo.products;

            this.locations = this.fetchLocations(requests);

            this.taxContext = this.fetchTaxContext();
        }

        private TaxContext fetchTaxContext() {
            var productIdsNeedTax = this.variants.values().stream()
                    .filter(VariantDto::isTaxable)
                    .map(VariantDto::getProductId)
                    .filter(this.products::containsKey)
                    .collect(Collectors.toSet());

            return this.taxContext = this.fetchTaxContext();
        }

        private Map<Integer, Location> fetchLocations(List<OrderEditRequest.AddVariant> requests) {
            var locationIds = requests.stream()
                    .map(OrderEditRequest.AddVariant::getVariantId)
                    .filter(NumberUtils::isPositive)
                    .distinct()
                    .toList();

            boolean includeDefaultLocation = requests.size() != locationIds.size();

            return this.needLocations(locationIds, includeDefaultLocation);
        }

        private VariantInfo fetchVariantInfo(List<OrderEditRequest.AddVariant> requests) {
            var variantIds = requests.stream()
                    .map(OrderEditRequest.AddVariant::getVariantId)
                    .filter(NumberUtils::isPositive)
                    .distinct()
                    .toList();

            return this.needVariantInfo(variantIds);
        }


        @Override
        public VariantDto getVariantById(int variantId) {
            return null;
        }

        @Override
        public ProductDto getProductById(int productId) {
            return null;
        }

        @Override
        public Location getLocationById(Integer locationId) {
            return null;
        }

        @Override
        public TaxContext taxContext() {
            return null;
        }

    }

    private abstract class AbstractContext<T> implements BaseContext<T> {
        private final OrderEdit orderEdit;
        private final T request;
        private @Nullable Order order;

        protected AbstractContext(OrderEditId orderEditId, T request) {
            this.orderEdit = fetchOrderEdit(orderEditId);
            this.request = request;
        }

        protected AbstractContext(OrderEdit orderEdit, T request) {
            this.orderEdit = orderEdit;
            this.request = request;
        }

        @Override
        public OrderEdit orderEdit() {
            return this.orderEdit;
        }

        @Override
        public T request() {
            return this.request;
        }

        private int storeId() {
            return this.orderEdit.getId().getStoreId();
        }

        private Order needOrder() {
            if (this.order != null) return this.order;
            this.order = fetchOrder(storeId(), this.orderEdit.getOrderId());
            return this.order;
        }

        protected final VariantInfo needVariantInfo(List<Integer> variantIds) {
            if (CollectionUtils.isEmpty(variantIds)) {
                return new VariantInfo(Map.of(), Map.of());
            }

            var variants = productDao.findVariantByListId(storeId(), variantIds)
                    .stream()
                    .collect(Collectors.toMap(VariantDto::getId, Function.identity()));
            String variantsNotFound = variantIds.stream()
                    .filter(variantId -> !variants.containsKey(variantId))
                    .map(String::valueOf)
                    .collect(Collectors.joining(" ,"));

            if (!variantsNotFound.isEmpty()) {
                throw new ConstrainViolationException(
                        "variants",
                        "Variants not found with id %s".formatted(variantsNotFound)
                );
            }

            var productIds = variants.values().stream()
                    .map(VariantDto::getId)
                    .distinct()
                    .toList();

            var products = productDao.findProductByListId(storeId(), productIds)
                    .stream().collect(Collectors.toMap(ProductDto::getId, Function.identity()));

            return new VariantInfo(variants, products);
        }

        protected final Map<Integer, Location> needLocations(List<Integer> locationIds, boolean includeDefaultLocation) {
            assert CollectionUtils.isNotEmpty(locationIds) || includeDefaultLocation : "Request for AddVariants is invalid";

            var filterBuilder = LocationFilter.builder();

            if (CollectionUtils.isNotEmpty(locationIds)) {
                filterBuilder.ids(locationIds);
            }

            if (includeDefaultLocation) filterBuilder.defaultLocation(true);

            var locationResponses = adminClient.locationFilter(storeId(), filterBuilder.build());

            var locationMap = locationResponses.stream()
                    .collect(Collectors.toMap(
                            location -> (int) location.getId(),
                            Function.identity(),
                            (location1, location2) -> onThrowWithDuplicate(location1, location2, locationResponses),
                            HashMap::new
                    ));

            if (CollectionUtils.isNotEmpty(locationIds)) {
                String locationNotFound = locationIds.stream()
                        .filter(l -> !locationMap.containsKey(l))
                        .map(String::valueOf)
                        .collect(Collectors.joining(" ,"));

                if (!locationNotFound.isEmpty()) {
                    throw new ConstrainViolationException(
                            "locations",
                            "Location not found with id = %s".formatted(locationNotFound)
                    );
                }
            }

            if (includeDefaultLocation) {
                var defaultLocations = locationResponses.stream()
                        .filter(Location::isDefaultLocation)
                        .toList();
                if (defaultLocations.isEmpty()) {
                    throw new IllegalStateException("Require one Default Location");
                }
                if (defaultLocations.size() > 1) {
                    log.info("Found more than one default location in {}", storeId());
                }
                locationMap.put(null, defaultLocations.get(0));
            }

            return locationMap;
        }

        protected final TaxContext needTaxes(Set<Integer> productIds) {
            if (CollectionUtils.isEmpty(productIds)) {
                return new TaxContext();
            }

            productIds.add(0);

            String countryCode = OrderEditUtils.getCountryCode(needOrder());
            TaxSetting taxSetting = taxHelper.getTaxSetting(storeId(), countryCode, productIds, false);

            taxSetting = taxSetting.toBuilder().taxIncluded(needOrder().isTaxIncluded()).build();

            return new TaxContext(taxSetting);
        }

        protected record VariantInfo(Map<Integer, VariantDto> variants, Map<Integer, ProductDto> products) {

        }

        private <T> T onThrowWithDuplicate(T location1, T location2, List<T> locationResponses) {
            if (log.isDebugEnabled()) {
                var locationsAsString = locationResponses.stream()
                        .map(Object::toString)
                        .collect(Collectors.joining(", \n"));

                log.debug(
                        """
                                [Duplicate Location Detected]
                                Fetched location list ({} items):
                                {}
                                Conflicting entries:
                                - Location1: {}
                                - Location2: {}
                                """,
                        locationResponses.size(),
                        locationsAsString,
                        location1,
                        location2
                );
            }

            throw new IllegalStateException("Duplicate Location ID found in location response: " + location1);
        }
    }

    public interface NeedTax {
        TaxContext taxContext();
    }

    public interface BaseContext<T> {
        OrderEdit orderEdit();

        T request();
    }
}


