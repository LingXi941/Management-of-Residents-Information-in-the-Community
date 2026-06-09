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

    /** 按住户ID删除缴费记录 */
    @Delete("DELETE FROM payment WHERE resident_id = #{residentId}")
    int deleteByResidentId(@Param("residentId") Integer residentId);
}
