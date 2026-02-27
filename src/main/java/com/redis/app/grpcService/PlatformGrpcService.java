package com.redis.app.grpcService;

import com.redis.app.dto.OrderDTO;
import com.redis.app.entity.PaginatedResult;
import com.redis.app.entity.ProductEntity;
import com.redis.app.exception.GlobalGrpcExceptionHandler;
import com.redis.app.exception.InvalidArgumentException;
import com.redis.app.proto.*;
import com.redis.app.service.OrderService;
import com.redis.app.service.ProductService;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.Slice;
import io.micronaut.grpc.annotation.GrpcService;
import jakarta.inject.Inject;

import java.util.List;

@GrpcService
public class PlatformGrpcService extends PlatformServiceGrpc.PlatformServiceImplBase {

    private final ProductService productService;
    private final OrderService orderService;

    @Inject
    public PlatformGrpcService(ProductService productService,
                               OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
    }

    @Override
    public void createProduct(CreateProductRequest request,
                              StreamObserver<ProductResponse> responseObserver) {

        ProductResponse response =
                productService.createProduct(
                        request.getProductName(),
                        request.getPrice());

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getProduct(ProductRequest request,
                           StreamObserver<ProductResponse> responseObserver) {

        ProductResponse response =
                productService.getProductById(request.getProductId());

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void placeOrder(OrderRequest request,
                           StreamObserver<OrderResponse> responseObserver) {

        OrderDTO orderDTO =
                orderService.placeOrder(
                        request.getUserId(),
                        request.getProductId());

        OrderResponse response = OrderResponse.newBuilder()
                .setStatus("ORDER_PLACED")
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void bothSliceAndPage(BothSliceAndPageRequest request,
                                 StreamObserver<BothSliceAndPageResponse> responseObserver) {

            try {
                productService.checkPageAndSize(request.getPage(), request.getSize());

                PaginatedResult<ProductEntity> result =
                        productService.getProducts(
                                request.getPage(),
                                request.getSize(),
                                request.getContent());

                List<ProductResponse> responses =
                        result.getContent()
                                .stream()
                                .map(this::mapToProto)
                                .toList();

                BothSliceAndPageResponse response =
                        BothSliceAndPageResponse.newBuilder()
                                .addAllProduct(responses)
                                .setContent(request.getContent())
                                .setTotalElements(result.getTotalElements())
                                .setTotalPage((int) result.getTotalPages())
                                .setCurrentPage(result.getCurrentPage())
                                .setHasNext(result.isHasNext())
                                .build();

                responseObserver.onNext(response);
                responseObserver.onCompleted();
            }catch (StatusRuntimeException e) {
                responseObserver.onError(e);
            } catch (RuntimeException e) {
                Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException();
            }
    }

    @Override
    public void listProducts(ListProductsRequest request,
                             StreamObserver<ListProductsResponse> responseObserver) {

        try {
            productService.checkPageAndSize(request.getPage(), request.getSize());

            Pageable pageable =
                    Pageable.from(request.getPage(), request.getSize());

            Slice<ProductEntity> products =
                    productService.list(pageable);

            ListProductsResponse.Builder builder =
                    ListProductsResponse.newBuilder();

            for (ProductEntity product : products) {
                builder.addProducts(mapToProto(product));
            }

            builder.setHasNext(products.hasNext());

            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (StatusRuntimeException e) {
        responseObserver.onError(e);
    } catch (RuntimeException e) {
        Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException();
    }
    }

    @Override
    public void listProductsPage(ListProductsPageRequest request,
                                 StreamObserver<ListProductsPageResponse> responseObserver) {
        try {
            productService.checkPageAndSize(request.getPage(), request.getSize());

            Pageable pageable =
                    Pageable.from(request.getPage(), request.getSize());

            Page<ProductEntity> page =
                    productService.listAll(pageable);

            ListProductsPageResponse.Builder builder =
                    ListProductsPageResponse.newBuilder();

            for (ProductEntity product : page) {
                builder.addProducts(mapToProto(product));
            }

            builder.setTotalElements(page.getTotalSize())
                    .setTotalPage(page.getTotalPages())
                    .setCurrentPage(request.getPage());

            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (StatusRuntimeException e) {
            responseObserver.onError(e);
        } catch (RuntimeException e) {
            Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException();
        }
    }

    private ProductResponse mapToProto(ProductEntity product) {
        return ProductResponse.newBuilder()
                .setProductId(product.getId())
                .setName(product.getProductName())
                .setPrice(product.getPrice())
                .build();
    }
}