package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.OperateLog;
import java.util.List;

/**
 * 操作日志服务接口
 */
public interface OperateLogService {

    void log(Integer adminId, String operateType, String operateDesc, String ip);

    List<OperateLog> findAll();
}
