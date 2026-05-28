package com.ttl.farm_system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ttl.farm_common.result.BaseResult;
import com.ttl.farm_system.entity.DictData;
import com.ttl.farm_system.service.DictDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 字典数据接口
 */
@RestController
@RequestMapping("/dictData")
public class DictDataController {

    @Autowired
    private DictDataService dictDataService;

    /**
     * 分页查询字典数据
     *
     * @param pageNum   当前页码，默认1
     * @param pageSize  每页条数，默认10
     * @param dictLabel 字典标签（可选）
     * @param dictType  字典类型id（可选）
     * @param status    状态（可选）
     * @return 字典数据分页数据
     */
    @GetMapping("/list")
    public BaseResult<IPage<DictData>> getDictDataList(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "dictLabel", required = false) String dictLabel,
            @RequestParam(value = "dictType", required = false) Long dictType,
            @RequestParam(value = "status", required = false) String status) {
        IPage<DictData> result = dictDataService.findDictDataPage(pageNum, pageSize, dictLabel, dictType, status);
        return BaseResult.ok(result);
    }

    /**
     * 根据id查询字典数据详情
     *
     * @param id 字典数据主键
     * @return 字典数据信息
     */
    @GetMapping("/getDictDataById")
    public BaseResult<DictData> getDictDataById(@RequestParam("id") Long id) {
        DictData dictData = dictDataService.findById(id);
        return BaseResult.ok(dictData);
    }

    /**
     * 根据字典类型查询字典数据信息
     *
     * @param dictType 字典类型id
     * @return 字典数据列表
     */
    @GetMapping("/getDictDataByType")
    public BaseResult<List<DictData>> listByDictType(@RequestParam("dictType") Long dictType) {
        List<DictData> list = dictDataService.getDictDataByType(dictType);
        return BaseResult.ok(list);
    }

    /**
     * 新增字典数据
     *
     * @param dictData 字典数据信息
     * @return 操作结果
     */
    @PostMapping("/addDictData")
    public BaseResult addDictData(@RequestBody DictData dictData) {
        dictDataService.addDictData(dictData);
        return BaseResult.ok();
    }

    /**
     * 修改字典数据
     *
     * @param dictData 字典数据信息
     * @return 操作结果
     */
    @PutMapping("/updateDictData")
    public BaseResult updateDictData(@RequestBody DictData dictData) {
        dictDataService.updateDictData(dictData);
        return BaseResult.ok();
    }

    /**
     * 删除字典数据
     *
     * @param dictCodes 字典数据主键，多个以逗号分隔
     * @return 操作结果
     */
    @DeleteMapping("/deleteDictData")
    public BaseResult deleteDictData(@RequestParam("dictCodes") String dictCodes) {
        List<Long> idList = Arrays.stream(dictCodes.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        dictDataService.deleteDictData(idList);
        return BaseResult.ok();
    }

    
}
