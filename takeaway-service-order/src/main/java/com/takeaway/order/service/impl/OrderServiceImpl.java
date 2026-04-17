package com.takeaway.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.takeaway.api.client.CartClient;
import com.takeaway.api.client.ProductClient;
import com.takeaway.api.client.UserClient;
import com.takeaway.api.dto.AddressInfoDTO;
import com.takeaway.api.dto.CartItemDTO;
import com.takeaway.api.dto.PaySuccessCallbackDTO;
import com.takeaway.api.dto.ProductInfoDTO;
import com.takeaway.common.result.Result;
import com.takeaway.common.constant.OrderStatusEnum;
import com.takeaway.common.exception.BusinessException;
import com.takeaway.order.dto.OrderCreateFromCartRequest;
import com.takeaway.order.dto.OrderCreateItemDTO;
import com.takeaway.order.dto.OrderCreateRequest;
import com.takeaway.order.entity.OrderDetail;
import com.takeaway.order.entity.OrderInfo;
import com.takeaway.order.mapper.OrderDetailMapper;
import com.takeaway.order.mapper.OrderMapper;
import com.takeaway.order.service.OrderService;
import com.takeaway.order.vo.OrderCreateResponse;
import com.takeaway.order.vo.OrderDetailVO;
import com.takeaway.order.vo.OrderInfoVO;
import com.takeaway.order.vo.OrderSummaryVO;
import com.takeaway.order.vo.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 订单业务实现类。
 * 这里后续需要完成：
 * 1. 调用 UserClient、ProductClient、CartClient。
 * 2. 校验价格、生成订单、清空购物车。
 * 3. 维护订单状态流转。
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final UserClient userClient;
    private final ProductClient productClient;
    private final CartClient cartClient;

    @Override
    @Transactional
    public OrderCreateResponse createOrderFromCart(OrderCreateFromCartRequest request) {
        if (request == null) {
            throw new BusinessException("请求体不能为空");
        }
        if (request.getUserId() == null) {
            throw new BusinessException("userId不能为空");
        }
        if (request.getAddressId() == null) {
            throw new BusinessException("addressId不能为空");
        }

        // 任务6：下单前校验用户与地址信息（调用 user 服务）
        Result<AddressInfoDTO> addrResult = userClient.getAddressById(request.getAddressId());
        AddressInfoDTO addr = addrResult == null ? null : addrResult.getData();
        if (addr == null) {
            throw new BusinessException("收货地址不存在");
        }
        if (!request.getUserId().equals(addr.getUserId())) {
            throw new BusinessException("收货地址不属于当前用户");
        }

        // 任务8：查询购物车选中项（结算用）
        Result<List<CartItemDTO>> cartResult = cartClient.listCheckedItems(request.getUserId());
        List<CartItemDTO> cartItems = cartResult == null ? null : cartResult.getData();
        if (cartItems == null || cartItems.isEmpty()) {
            throw new BusinessException("购物车为空");
        }

        // 转成下单 item（这里只取最小字段：productId + quantity）
        List<OrderCreateItemDTO> items = cartItems.stream().map(ci -> {
            if (ci == null || ci.getProductId() == null || ci.getQuantity() == null) {
                throw new BusinessException("购物车数据异常");
            }
            OrderCreateItemDTO it = new OrderCreateItemDTO();
            it.setProductId(ci.getProductId());
            it.setQuantity(ci.getQuantity());
            // name/price 会在后续通过商品服务补齐；这里先占位避免 NPE
            it.setProductName("N/A");
            it.setProductPrice(java.math.BigDecimal.ZERO);
            return it;
        }).collect(java.util.stream.Collectors.toList());

        // 复用现有 createOrder 的商品服务查价逻辑：构造 OrderCreateRequest
        OrderCreateRequest createReq = new OrderCreateRequest();
        createReq.setUserId(request.getUserId());
        createReq.setAddressId(request.getAddressId());
        createReq.setRemark(request.getRemark());
        createReq.setItems(items);

        OrderCreateResponse resp = createOrder(createReq);

        // 任务8：下单成功后清空已选中购物车项
        cartClient.clearCheckedItems(request.getUserId());

        return resp;
    }

    @Override
    public void markPaid(PaySuccessCallbackDTO callback) {
        if (callback == null) {
            throw new BusinessException("请求体不能为空");
        }
        if (callback.getOrderNo() == null || callback.getOrderNo().trim().isEmpty()) {
            throw new BusinessException("orderNo不能为空");
        }

        OrderInfo info = orderMapper.selectOne(
                new LambdaQueryWrapper<OrderInfo>()
                        .eq(OrderInfo::getOrderNo, callback.getOrderNo())
                        .last("limit 1")
        );
        if (info == null) {
            throw new BusinessException("订单不存在");
        }

        Integer current = info.getStatus();
        if (current != null && current.equals(OrderStatusEnum.PAID.getCode())) {
            // 幂等：重复回调直接放行
            return;
        }
        if (current != null && (current.equals(OrderStatusEnum.CANCELLED.getCode()) || current.equals(OrderStatusEnum.COMPLETED.getCode()))) {
            throw new BusinessException("当前订单状态不允许支付回调");
        }

        // 这里复用已有状态流转校验（只允许前进）
        updateOrderStatus(info.getId(), OrderStatusEnum.PAID.getCode());
    }

    @Override
    public OrderInfoVO getOrderDetail(Long orderId) {
        if (orderId == null) {
            throw new BusinessException("orderId不能为空");
        }

        OrderInfo info = orderMapper.selectById(orderId);
        if (info == null) {
            throw new BusinessException("订单不存在");
        }

        List<OrderDetail> details = orderDetailMapper.selectList(
                new LambdaQueryWrapper<OrderDetail>()
                        .eq(OrderDetail::getOrderId, orderId)
                        .orderByAsc(OrderDetail::getId)
        );

        OrderInfoVO vo = new OrderInfoVO();
        vo.setId(info.getId());
        vo.setOrderNo(info.getOrderNo());
        vo.setUserId(info.getUserId());
        vo.setAddressId(info.getAddressId());
        vo.setTotalAmount(info.getTotalAmount());
        vo.setPayAmount(info.getPayAmount());
        vo.setStatus(info.getStatus());
        vo.setRemark(info.getRemark());
        vo.setCreateTime(info.getCreateTime());
        vo.setUpdateTime(info.getUpdateTime());
        vo.setDetails(details.stream().map(d -> {
            OrderDetailVO dv = new OrderDetailVO();
            dv.setId(d.getId());
            dv.setProductId(d.getProductId());
            dv.setProductName(d.getProductName());
            dv.setProductPrice(d.getProductPrice());
            dv.setQuantity(d.getQuantity());
            dv.setAmount(d.getAmount());
            return dv;
        }).collect(Collectors.toList()));

        return vo;
    }

    @Override
    public PageResult<OrderSummaryVO> pageOrders(Long userId, long page, long size) {
        if (userId == null) {
            throw new BusinessException("userId不能为空");
        }
        if (page <= 0 || size <= 0) {
            throw new BusinessException("page/size必须为正数");
        }

        Page<OrderInfo> mpPage = new Page<>(page, size);
        Page<OrderInfo> result = orderMapper.selectPage(
                mpPage,
                new LambdaQueryWrapper<OrderInfo>()
                        .eq(OrderInfo::getUserId, userId)
                        .orderByDesc(OrderInfo::getCreateTime)
        );

        List<OrderSummaryVO> records = result.getRecords().stream().map(o -> {
            OrderSummaryVO s = new OrderSummaryVO();
            s.setId(o.getId());
            s.setOrderNo(o.getOrderNo());
            s.setTotalAmount(o.getTotalAmount());
            s.setPayAmount(o.getPayAmount());
            s.setStatus(o.getStatus());
            s.setCreateTime(o.getCreateTime());
            return s;
        }).collect(Collectors.toList());

        return new PageResult<>(
                result.getTotal(),
                result.getPages(),
                result.getCurrent(),
                result.getSize(),
                records
        );
    }

    @Override
    public void updateOrderStatus(Long orderId, Integer newStatus) {
        if (orderId == null) {
            throw new BusinessException("orderId不能为空");
        }
        OrderStatusEnum target = OrderStatusEnum.fromCode(newStatus);
        if (target == null) {
            throw new BusinessException("非法订单状态");
        }

        OrderInfo info = orderMapper.selectById(orderId);
        if (info == null) {
            throw new BusinessException("订单不存在");
        }

        Integer current = info.getStatus();
        if (current == null) {
            current = OrderStatusEnum.PENDING_PAYMENT.getCode();
        }

        // 简化版流转规则：不允许回退；已取消/已完成不允许再改；同状态重复更新直接放行
        if (current.equals(newStatus)) {
            return;
        }
        if (current.equals(OrderStatusEnum.CANCELLED.getCode()) || current.equals(OrderStatusEnum.COMPLETED.getCode())) {
            throw new BusinessException("当前订单状态不允许修改");
        }
        if (newStatus < current) {
            throw new BusinessException("订单状态不允许回退");
        }

        OrderInfo toUpdate = new OrderInfo();
        toUpdate.setId(orderId);
        toUpdate.setStatus(newStatus);
        int updated = orderMapper.updateById(toUpdate);
        if (updated != 1) {
            throw new BusinessException("更新订单状态失败");
        }
    }

    @Override
    @Transactional
    public OrderCreateResponse createOrder(OrderCreateRequest request) {
        if (request == null) {
            throw new BusinessException("请求体不能为空");
        }
        if (request.getUserId() == null) {
            throw new BusinessException("userId不能为空");
        }
        if (request.getAddressId() == null) {
            throw new BusinessException("addressId不能为空");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessException("items不能为空");
        }

        // 任务6：下单前校验用户与地址信息（调用 user 服务）
        Result<AddressInfoDTO> addrResult = userClient.getAddressById(request.getAddressId());
        AddressInfoDTO addr = addrResult == null ? null : addrResult.getData();
        if (addr == null) {
            throw new BusinessException("收货地址不存在");
        }
        if (!request.getUserId().equals(addr.getUserId())) {
            throw new BusinessException("收货地址不属于当前用户");
        }

        // 任务7：创建订单时调用 merchant 服务，校验商品存在并以服务端价格计算
        List<Long> productIds = request.getItems().stream()
                .map(OrderCreateItemDTO::getProductId)
                .collect(Collectors.toList());
        if (productIds.stream().anyMatch(id -> id == null)) {
            throw new BusinessException("productId不能为空");
        }

        Result<List<ProductInfoDTO>> productResult = productClient.batchGetProducts(productIds);
        List<ProductInfoDTO> products = productResult == null ? null : productResult.getData();
        if (products == null || products.isEmpty()) {
            throw new BusinessException("商品不存在");
        }

        Map<Long, ProductInfoDTO> productMap = new HashMap<>();
        for (ProductInfoDTO p : products) {
            if (p != null && p.getId() != null) {
                productMap.put(p.getId(), p);
            }
        }

        BigDecimal total = BigDecimal.ZERO;
        for (OrderCreateItemDTO item : request.getItems()) {
            if (item.getProductId() == null || item.getQuantity() == null) {
                throw new BusinessException("items参数不完整");
            }
            if (item.getQuantity() <= 0) {
                throw new BusinessException("quantity必须>=1");
            }

            ProductInfoDTO p = productMap.get(item.getProductId());
            if (p == null) {
                throw new BusinessException("商品不存在: " + item.getProductId());
            }
            if (p.getPrice() == null) {
                throw new BusinessException("商品价格异常: " + item.getProductId());
            }
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        String orderNo = "O" + UUID.randomUUID().toString().replace("-", "");

        OrderInfo info = new OrderInfo();
        info.setOrderNo(orderNo);
        info.setUserId(request.getUserId());
        info.setAddressId(request.getAddressId());
        info.setTotalAmount(total);
        info.setPayAmount(total);
        info.setStatus(OrderStatusEnum.PENDING_PAYMENT.getCode());
        info.setRemark(request.getRemark());
        orderMapper.insert(info);

        for (OrderCreateItemDTO item : request.getItems()) {
            ProductInfoDTO p = productMap.get(item.getProductId());
            OrderDetail d = new OrderDetail();
            d.setOrderId(info.getId());
            d.setProductId(item.getProductId());
            d.setProductName(p.getName());
            d.setProductPrice(p.getPrice());
            d.setQuantity(item.getQuantity());
            d.setAmount(p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            orderDetailMapper.insert(d);
        }

        OrderCreateResponse resp = new OrderCreateResponse();
        resp.setOrderId(info.getId());
        resp.setOrderNo(orderNo);
        resp.setPayAmount(total);
        return resp;
    }
}
