package com.ttl.farm_common.exception;

import com.ttl.farm_common.result.CodeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;

/*
* 自定义的业务异常
* */
@Data
@AllArgsConstructor
public class BusException extends RuntimeException{
    //状态码+错误信息
    private CodeEnum codeEnum;

}
