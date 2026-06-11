package com.shopping.communitymanagement.mapper;

import com.shopping.communitymanagement.entity.Payment;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 缴费记录 Mapper
 */
@Mapper
public interface PaymentMapper {

    @Select("SELECT * FROM payment WHERE resident_id = #{residentId} ORDER BY pay_year DESC, pay_month DESC")
    List<Payment> findByResidentId(@Param("residentId") Integer residentId);

    @Select("SELECT * FROM payment WHERE resident_id = #{residentId} AND pay_year = #{year} ORDER BY pay_month")
    List<Payment> findByResidentIdAndYear(@Param("residentId") Integer residentId, @Param("year") Integer year);

    @Insert("INSERT INTO payment(resident_id, pay_year, pay_month, rent, utilities, property_fee, status, create_time) " +
            "VALUES(#{residentId}, #{payYear}, #{payMonth}, #{rent}, #{utilities}, #{propertyFee}, #{status}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "paymentId")
    int insert(Payment payment);

    /** 按住户ID列表+年月+创建时间戳批量更新缴费状态 */
    @Update("<script>" +
            "UPDATE payment SET status = #{status} WHERE pay_year = #{year} AND pay_month = #{month} " +
            "AND create_time = #{createTime} " +
            "AND resident_id IN " +
            "<foreach collection='residentIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    int updateStatusByResidentIds(@Param("residentIds") List<Integer> residentIds,
                                   @Param("year") Integer year,
                                   @Param("month") Integer month,
                                   @Param("createTime") String createTime,
                                   @Param("status") Integer status);

    /** 按住户ID删除缴费记录 */
    @Delete("DELETE FROM payment WHERE resident_id = #{residentId}")
    int deleteByResidentId(@Param("residentId") Integer residentId);

    /** 管理员查询所有账单（按房间+发送批次分组，每批次一条，带缴费人信息） */
    @Select("SELECT MIN(p.payment_id) AS payment_id, MIN(p.resident_id) AS resident_id, " +
            "p.pay_year, p.pay_month, " +
            "MAX(p.rent) AS rent, MAX(p.utilities) AS utilities, MAX(p.property_fee) AS property_fee, " +
            "MAX(p.status) AS status, p.create_time, " +
            "b.building_name, r.unit, r.room, " +
            "(SELECT r2.name FROM payment p2 " +
            "JOIN resident r2 ON p2.resident_id = r2.resident_id " +
            "WHERE r2.building_id = r.building_id AND r2.unit = r.unit " +
            "AND r2.room = r.room AND p2.pay_year = p.pay_year " +
            "AND p2.pay_month = p.pay_month AND p2.create_time = p.create_time " +
            "AND p2.status = 1 LIMIT 1) AS payer_name " +
            "FROM payment p " +
            "JOIN resident r ON p.resident_id = r.resident_id " +
            "JOIN building b ON r.building_id = b.building_id " +
            "GROUP BY r.building_id, r.unit, r.room, p.pay_year, p.pay_month, p.create_time " +
            "ORDER BY b.building_id, r.unit, r.room, p.pay_year DESC, p.pay_month DESC")
    List<Payment> findAllBills();
}
