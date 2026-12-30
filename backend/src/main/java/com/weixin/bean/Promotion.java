package com.weixin.bean;

import lombok.Data;

/**
 * 满减促销规则：满 k 元减 v 元
 */
@Data
public class Promotion {
    private Integer k;
    private Integer v;
    private Double promotionPrice;
    private Double promotionDiff;
}
