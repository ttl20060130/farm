package com.ttl.farm_plant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ttl.farm_plant.entity.TaskBatch;
import org.apache.ibatis.annotations.Mapper;

/**
 * 种植批次数据访问层
 */
@Mapper
public interface TaskBatchMapper extends BaseMapper<TaskBatch> {
}