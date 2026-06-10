package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.entity.OperateLog;
import com.shopping.communitymanagement.mapper.OperateLogMapper;
import com.shopping.communitymanagement.service.OperateLogService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    @Override
    public Map<String, Object> selectPage(int page, int size) {
        int offset = (page - 1) * size;
        List<OperateLog> list = operateLogMapper.selectPage(offset, size);
        int total = operateLogMapper.countPage();
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return result;
    }
}
