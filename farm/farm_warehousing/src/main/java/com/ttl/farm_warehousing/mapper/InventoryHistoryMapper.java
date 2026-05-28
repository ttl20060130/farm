package com.ttl.farm_warehousing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ttl.farm_warehousing.entity.InventoryHistory;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 库存记录数据访问层
 */
public interface InventoryHistoryMapper extends BaseMapper<InventoryHistory> {

    /**
     * 分页查询库存历史信息（关联商品和规格信息）
     *
     * @param page 分页参数
     * @param warehouseId 仓库ID
     * @param areaId 库区ID
     * @param itemName 商品名称
     * @param itemCode 商品编号
     * @param skuName 规格名称
     * @param skuCode 规格编号
     * @param orderType 操作类型
     * @param orderNo 操作单号
     * @return 库存历史分页信息
     */
    @Select("<script>" +
            "SELECT ih.id, ih.warehouse_id, ih.area_id, ih.sku_id, ih.quantity, " +
            "ih.production_date, ih.expiration_date, ih.amount, ih.order_id, " +
            "ih.order_no, ih.order_type, ih.remark, ih.create_by, ih.create_time, " +
            "ih.update_by, ih.update_time, " +
            "w.warehouse_name, a.area_name, it.item_name, s.sku_name " +
            "FROM wh_inventory_history ih " +
            "LEFT JOIN wh_warehouse w ON ih.warehouse_id = w.id " +
            "LEFT JOIN wh_area a ON ih.area_id = a.id " +
            "LEFT JOIN wh_item_sku s ON ih.sku_id = s.id " +
            "LEFT JOIN wh_item it ON s.item_id = it.id " +
            "WHERE 1=1 " +
            "<if test='warehouseId != null'> AND ih.warehouse_id = #{warehouseId} </if>" +
            "<if test='areaId != null'> AND ih.area_id = #{areaId} </if>" +
            "<if test='orderType != null'> AND ih.order_type = #{orderType} </if>" +
            "<if test='orderNo != null and orderNo != \"\"'> AND ih.order_no LIKE CONCAT('%', #{orderNo}, '%') </if>" +
            "<if test='itemName != null and itemName != \"\"'> AND it.item_name LIKE CONCAT('%', #{itemName}, '%') </if>" +
            "<if test='itemCode != null and itemCode != \"\"'> AND it.item_code LIKE CONCAT('%', #{itemCode}, '%') </if>" +
            "<if test='skuName != null and skuName != \"\"'> AND s.sku_name LIKE CONCAT('%', #{skuName}, '%') </if>" +
            "<if test='skuCode != null and skuCode != \"\"'> AND s.sku_code LIKE CONCAT('%', #{skuCode}, '%') </if>" +
            "ORDER BY ih.create_time DESC" +
            "</script>")
    IPage<InventoryHistory> selectInventoryHistoryPageWithDetails(Page<InventoryHistory> page,
                                                                  @Param("warehouseId") Long warehouseId,
                                                                  @Param("areaId") Long areaId,
                                                                  @Param("itemName") String itemName,
                                                                  @Param("itemCode") String itemCode,
                                                                  @Param("skuName") String skuName,
                                                                  @Param("skuCode") String skuCode,
                                                                  @Param("orderType") Integer orderType,
                                                                  @Param("orderNo") String orderNo);
}
