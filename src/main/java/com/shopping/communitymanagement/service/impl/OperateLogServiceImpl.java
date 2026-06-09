package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.entity.OperateLog;
import com.shopping.communitymanagement.mapper.OperateLogMapper;
import com.shopping.communitymanagement.service.OperateLogService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 操作日志服务实现
 */
@Service
public class OperateLogServiceImpl implements OperateLogService {

    private final OperateLogMapper operateLogMapper;

    public OperateLogServiceImpl(OperateLogMapper operateLogMapper) {
        this.operateLogMapper = operateLogMapper;
    }

    @Override
    public void log(Integer adminId, String operateType, String operateDesc, String ip) {
        OperateLog log = new OperateLog();
        log.setAdminId(adminId);
        log.setOperateType(operateType);
        log.setOperateDesc(operateDesc);
        log.setIp(ip);
        operateLogMapper.insert(log);
    }

    @Override
    public List<OperateLog> findAll() {
        return operateLogMapper.findAll();
    }
}
