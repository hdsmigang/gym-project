package com.gym.service;

import com.gym.common.PageVO;
import com.gym.dto.order.OrderEnrollRequest;
import com.gym.dto.order.OrderQuery;
import com.gym.entity.CourseOrder;

public interface CourseOrderService {

    /** 当前会员报名课程 */
    CourseOrder enroll(OrderEnrollRequest req);

    /** 当前会员取消订单 */
    void cancelByMember(Long orderId);

    /** 当前会员的订单分页 */
    PageVO<CourseOrder> myOrders(OrderQuery query);

    /** 管理端订单分页 */
    PageVO<CourseOrder> adminPage(OrderQuery query);

    CourseOrder detail(Long orderId);

    /** 管理端退款 */
    void refund(Long orderId);
}
