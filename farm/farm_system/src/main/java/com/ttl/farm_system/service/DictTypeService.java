package com.ttl.farm_system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ttl.farm_common.exception.BusException;
import com.ttl.farm_common.result.CodeEnum;
import com.ttl.farm_system.entity.DictData;
import com.ttl.farm_system.entity.DictType;
import com.ttl.farm_system.mapper.DictDataMapper;
import com.ttl.farm_system.mapper.DictTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 字典类型业务服务
 */
@Service
@Transactional
public class DictTypeService {

    @Autowired
    private DictTypeMapper dictTypeMapper;

    @Autowired
    private DictDataMapper dictDataMapper;

    /**
     * 分页查询字典类型
     *
     * @param page     当前页
     * @param size     每页条数
     * @param dictName 字典名称（可选）
     * @param status   状态（可选）
     * @return 字典类型分页数据
     */
    public IPage<DictType> findDictTypePage(int page, int size, String dictName, String status) {
        Page<DictType> pageObj = new Page<>(page, size);
        QueryWrapper<DictType> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(dictName)) {
            queryWrapper.like("dict_name", dictName);
        }
        if (StringUtils.hasText(status)) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("dict_id");
        return dictTypeMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据id查询字典类型详情
     *
     * @param id 字典类型主键
     * @return 字典类型信息，不存在时返回null
     */
    public DictType findById(Long id) {
        return dictTypeMapper.selectById(id);
    }

    /**
     * 新增字典类型
     *
     * @param dictType 字典类型信息
     * @return true表示成功，false表示失败
     */
    public boolean addDictType(DictType dictType) {
        QueryWrapper<DictType> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("dict_name", dictType.getDictName());
        DictType existDictType = dictTypeMapper.selectOne(queryWrapper);
        if (existDictType != null) {
            throw new BusException(CodeEnum.SYS_DICT_TYPE_EXIST);
        }

        if (!StringUtils.hasText(dictType.getStatus())) {
            dictType.setStatus("0");
        }
        return dictTypeMapper.insert(dictType) > 0;
    }

    /**
     * 修改字典类型
     *
     * @param dictType 字典类型信息
     * @return true表示成功，false表示失败
     */
    public boolean updateDictType(DictType dictType) {
        //检查字典名称是否存在(排除自己)
        QueryWrapper<DictType> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("dict_name", dictType.getDictName())
                .ne("dict_id", dictType.getDictId());
        DictType existDictType = dictTypeMapper.selectOne(queryWrapper);
        if (existDictType != null) {
            throw new BusException(CodeEnum.SYS_DICT_TYPE_EXIST);
        }
        return dictTypeMapper.updateById(dictType) > 0;
    }

    /**
     * 删除字典类型
     *
     * @param ids 字典类型主键列表
     * @return true表示成功，false表示失败
     */
    public boolean deleteDictType(List<Long> ids) {
        return dictTypeMapper.deleteBatchIds(ids) > 0;
    }

    /**
     * 查询所有有效字典类型
     * @return 有效字典类型
     */
    public List<DictType> findAll(){
        QueryWrapper<DictType> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "0");
        return dictTypeMapper.selectList(queryWrapper);
    }

}
