package com.custom.OrderService.order.application.service.orderedit.client;

import com.custom.OrderService.order.application.service.orderedit.client.location.Location;
import com.custom.OrderService.order.application.service.orderedit.client.location.LocationFilter;
import feign.RequestLine;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AdminClient {
    static AdminClientBuilder builder() {
        return new AdminClientBuilder();
    }

    @RequestLine("GET /admin/products/test")
    Response productTest();

    @RequestLine("GET /admin/customers/{storeId}/{id}")
    Customer customerGet(
            @Param("storeId") int storeId,
            @Param("id") int id
    );

    @RequestLine("GET /admin/customers/get_by_email?email={email}")
    Customer customerGetByEmail(
            @Param("email") String email);

    @RequestLine("GET /admin/customers/get_by_phone?phone={phone}")
    Customer customerGetByPhone(
            @Param("phone") String phone);

    List<OrderRouting> orderRouting(OrderRoutingRequest orderRoutingRequest, int storeId);

    @RequestLine("GET /admin/locations")
    List<Location> locationFilter(
            @Param("storeId") int storeId,
            LocationFilter locationFilter
    );
}
