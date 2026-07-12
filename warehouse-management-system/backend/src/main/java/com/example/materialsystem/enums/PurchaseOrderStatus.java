package com.example.materialsystem.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;
@Getter
@AllArgsConstructor
public enum PurchaseOrderStatus {
    PENDING(0,"待审核"),
    APPROVED(1,"已审核"),
    RECEIVE(2,"已入库"),
    CANCELLED(3,"已取消");

    private  final Integer code;
    private  final  String desc;

    public  static  String getDescByCode(Integer code){
        for (PurchaseOrderStatus status : values()){
            if(status.code.equals(code)){
                return status.desc;
            }
        }
        return  "未知";
    }
}
