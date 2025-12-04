package com.example.Product_Service.product.domain.product.model;

import com.example.Product_Service.ddd.AggregateRoot;
import com.example.Product_Service.product.domain.product.repository.ProductIdGenerator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Getter
@Entity(name = "products")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product extends AggregateRoot<Product> {

    @JsonIgnore
    @Transient
    @Setter
    private ProductIdGenerator idGenerator;

    @EmbeddedId
    @JsonUnwrapped
    private ProductId id;

    @NotBlank
    @Size(max = 320)
    private String name;
    @NotBlank
    @Size(max = 150)
    private String alias;

    @Enumerated(value = EnumType.STRING)
    private ProductStatus status;

    private Instant publisherOn;

    @Enumerated(EnumType.STRING)
    private Type type;

    private Instant createdOn;

    private Instant modifiedOn;

    @Embedded
    @JsonUnwrapped
    private @Valid ProductGeneralInfo generalInfo = new ProductGeneralInfo();

    @Embedded
    @JsonUnwrapped
    private @Valid ProductPricingInfo pricingInfo = new ProductPricingInfo();

    private boolean available;

    @OneToMany(mappedBy = "aggRoot", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<Variant> variants = new ArrayList<>();

    public enum ProductStatus {
        draft, active, archive
    }

    public enum Type {
        normal, combo, packsize
    }
}
