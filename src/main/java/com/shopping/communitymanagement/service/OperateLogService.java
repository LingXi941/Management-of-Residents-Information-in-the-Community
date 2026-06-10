package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.OperateLog;
import java.util.List;
import java.util.Map;

/**
 * 操作日志服务接口
 */
public interface OperateLogService {

    void log(Integer adminId, String operateType, String operateDesc, String ip);

    List<OperateLog> findAll();

    /** 分页查询 */
    Map<String, Object> selectPage(int page, int size);
}
