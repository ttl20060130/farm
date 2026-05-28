package com.ttl.farm_system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ttl.farm_common.exception.BusException;
import com.ttl.farm_common.result.CodeEnum;
import com.ttl.farm_system.entity.DictData;
import com.ttl.farm_system.mapper.DictDataMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 字典数据业务服务
 */
@Service
@Transactional
public class DictDataService {

    @Autowired
    private DictDataMapper dictDataMapper;

    /**
     * 分页查询字典数据
     *
     * @param page      当前页
     * @param size      每页条数
     * @param dictLabel 字典标签（可选）
     * @param dictType  字典类型id（可选）
     * @param status    状态（可选）
     * @return 字典数据分页结果
     */
    public IPage<DictData> findDictDataPage(int page, int size, String dictLabel, Long dictType, String status) {
        Page<DictData> pageObj = new Page<>(page, size);
        QueryWrapper<DictData> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(dictLabel)) {
            queryWrapper.like("dict_label", dictLabel);
        }
        if (dictType != null) {
            queryWrapper.eq("dict_type", dictType);
        }
        if (StringUtils.hasText(status)) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByAsc("dict_type");
        queryWrapper.orderByAsc("dict_sort");
        return dictDataMapper.selectPage(pageObj, queryWrapper);
    }

    /**
     * 根据id查询字典数据详情
     *
     * @param id 字典数据主键
     * @return 字典数据信息，不存在时返回null
     */
    public DictData findById(Long id) {
        return dictDataMapper.selectById(id);
    }

    /**
     * 根据字典类型查询字典数据信息
     *
     * @param dictType 字典类型id
     * @return 字典数据列表
     */
    public List<DictData> getDictDataByType(Long dictType) {
        return dictDataMapper.selectDictDataByType(dictType);
    }

    /**
     * 新增字典数据
     *
     * @param dictData 字典数据信息
     * @return true表示成功，false表示失败
     */
    public boolean addDictData(DictData dictData) {
        QueryWrapper<DictData> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("dict_type", dictData.getDictType())
                .eq("dict_value", dictData.getDictValue());
        DictData existDictData = dictDataMapper.selectOne(queryWrapper);
        if (existDictData != null) {
            throw new BusException(CodeEnum.SYS_DICT_DATA_EXIST);
        }
        dictData.setCreateTime(LocalDateTime.now());
        if (!StringUtils.hasText(dictData.getStatus())) {
            dictData.setStatus("0");
        }
        return dictDataMapper.insert(dictData) > 0;
    }

    /**
     * 修改字典数据
     *
     * @param dictData 字典数据信息
     * @return true表示成功，false表示失败
     */
    public boolean updateDictData(DictData dictData) {
        QueryWrapper<DictData> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("dict_type", dictData.getDictType())
                .eq("dict_value", dictData.getDictValue())
                .ne("dict_code", dictData.getDictCode());
        DictData existDictData = dictDataMapper.selectOne(queryWrapper);
        if (existDictData != null) {
            throw new BusException(CodeEnum.SYS_DICT_DATA_EXIST);
        }
        dictData.setUpdateTime(LocalDateTime.now());
        return dictDataMapper.updateById(dictData) > 0;
    }

    /**
     * 删除字典数据
     *
     * @param ids 字典数据主键列表
     * @return true表示成功，false表示失败
     */
    public boolean deleteDictData(List<Long> ids) {
        return dictDataMapper.deleteBatchIds(ids) > 0;
    }
}
