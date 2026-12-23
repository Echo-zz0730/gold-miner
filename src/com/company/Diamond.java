package com.company;

import java.awt.*;

public class Diamond extends Object {
    Diamond() {
        this.x = (int) (Math.random() * 700);
        this.y = (int) (Math.random() * 550 + 300);
        this.width = 34;
        this.height = 34;
        this.flag = false;
        this.m = 20; // 质量
        this.count = 600; // 积分
        this.type = 3; // 类型
        this.img = Toolkit.getDefaultToolkit().getImage("imgs/diamond.gif");
    }
}