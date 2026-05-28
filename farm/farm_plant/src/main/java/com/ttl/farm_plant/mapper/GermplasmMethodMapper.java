package com.ttl.farm_plant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ttl.farm_plant.entity.GermplasmMethod;
import org.apache.ibatis.annotations.Mapper;

/**
 * 种植方法数据访问层
 */
@Mapper
public interface GermplasmMethodMapper extends BaseMapper<GermplasmMethod> {
}