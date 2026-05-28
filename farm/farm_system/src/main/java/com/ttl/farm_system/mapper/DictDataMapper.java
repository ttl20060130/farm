package com.ttl.farm_system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ttl.farm_system.entity.DictData;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 字典数据数据访问接口
 */
public interface DictDataMapper extends BaseMapper<DictData> {

    /**
     * 根据字典类型查询字典数据信息
     *
     * @param dictType 字典类型id
     * @return 字典数据列表
     */
    List<DictData> selectDictDataByType(@Param("dictType") Long dictType);
}
