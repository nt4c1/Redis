package com.redis.app.service;

import com.redis.app.entity.PaginatedResult;
import com.redis.app.entity.ProductEntity;
import com.redis.app.exception.NotFoundException;
import com.redis.app.mapper.GenericMapper;
import com.redis.app.mapper.Mapper;
import com.redis.app.proto.ProductResponse;
import com.redis.app.repository.ProductRepository;
import com.redis.app.util.RedisUtil;
import io.grpc.Status;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.Slice;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.inject.Singleton;

@Singleton
public class ProductService {

    private final RedisUtil redisUtil;
    private final ProductRepository productRepository;
    private final Mapper mapper;
    private final GenericMapper  genericMapper;
    private final ObjectMapper objectMapper;

    public void checkPageAndSize(int page, int size) {
        if (page < 0 || size <= 0) {
            throw Status.INVALID_ARGUMENT
                    .withDescription("Either Page is negative or Size is less than or equal to zero")
                    .asRuntimeException();
        }
    }

    public ProductService(RedisUtil redisUtil,
                          ProductRepository productRepository, Mapper mapper, GenericMapper genericMapper, ObjectMapper objectMapper) {
        this.redisUtil = redisUtil;
        this.productRepository = productRepository;
        this.mapper = mapper;
        this.genericMapper = genericMapper;
        this.objectMapper = objectMapper;
    }

    public ProductResponse createProduct(String name, double price) {

        String id = String.valueOf((long)(Math.random() * 1_000_000));

        ProductEntity entity = new ProductEntity();
        entity.setId(id);
        entity.setProductName(name);
        entity.setPrice(price);

        productRepository.save(entity);

        ProductResponse response = mapper.mapPR(entity);

        redisUtil.set("product:" + id, response, 120);

        return response;
    }

    public ProductResponse getProductById(String productId) {

        String cacheKey = "product:" + productId;
        String lockKey = "lock:" + productId;

        ProductResponse cached =
                redisUtil.get(cacheKey, ProductResponse.class);

        if (cached != null) return cached;

        boolean locked = redisUtil.tryLock(lockKey, 5000);

        if (locked) {
            try {
                ProductEntity entity =
                        productRepository.findById(productId)
                                .orElseThrow(() ->
                                        new NotFoundException("Product not found"));

                ProductResponse response = mapper.mapPR(entity);

                redisUtil.set(cacheKey, response,
                        120 + (int)(Math.random()*30));

                return response;
            } finally {
                redisUtil.releaseLock(lockKey);
            }
        } else {
            try { Thread.sleep(50); } catch (InterruptedException ignored) {}
            return redisUtil.get(cacheKey, ProductResponse.class);
        }
    }
    public Slice<ProductEntity> list(Pageable pageable) { return productRepository.findAll(pageable);}

    public Page<ProductEntity> listAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public PaginatedResult<ProductEntity> getProducts(int page, int size,String type) {

        checkPageAndSize(page, size);

        Pageable pageable = Pageable.from(page, size);

        if("page".equalsIgnoreCase(type)) {
            Page<ProductEntity> pageResult = productRepository.findAll(pageable);
            return genericMapper.fromPage(pageResult);
        }
        else  if("slice".equalsIgnoreCase(type)) {
            Slice<ProductEntity> sliceResult = productRepository.findSlice(pageable);
            return genericMapper.fromSlice(sliceResult);
        }
        else {
            throw Status.INVALID_ARGUMENT.withDescription("Choose between page and slice").asRuntimeException();
        }
    }

    /*public PaginatedResult<ProductEntity> getProducts(int page,int size,String type) {
        Pageable pageable = Pageable.from(page, size);

        if("page".equalsIgnoreCase(type)) {
            Page<ProductEntity> pageResult =
                    productRepository.findAll(pageable);

            return new PaginatedResult<>(
                    pageResult.getContent(),
                    pageResult.getTotalSize(),
                    pageResult.getTotalPages(),
                    page,
                    size,
                    pageResult.hasNext()
            );
        }
        else {
            Slice<ProductEntity> sliceResult = productRepository.findAll(pageable);
            return new PaginatedResult<>(
                    sliceResult.getContent(),
                    0,
                    0,
                    page,
                    size,
                    sliceResult.hasNext()
            );
        }

    }*/
}