package com.company;

import java.awt.*;

public class Bg {
    // 关卡数
    static int level = 1;
    // 目标得分
    int goal = (level * 500) + 550;
    // 总分
    static int count = 0;
    // 药水数量
    static int waterNum = 3;
    // 药水状态
    static boolean waterFlag = false;
    // 开始时间
    long startTime;
    // 结束时间
    long endTime;
    // 药水价格
    int waterPrice = (int) (Math.random() * 10);
    // 市场情报道具价格
    int marketInfoPrice = (int) (Math.random() * 20) + 10;
    // 是否进入商店
    boolean shop = false;
    // 市场情报道具数量
    static int marketInfoNum = 0;
    // 选择状态：0-未选择, 1-购买药水, 2-购买情报, 3-两者都买
    int selection = 0;

    // 载入图片
    Image bg = Toolkit.getDefaultToolkit().getImage("imgs/bg.jpg");
    Image bg1 = Toolkit.getDefaultToolkit().getImage("imgs/bg1.jpg");
    Image peo = Toolkit.getDefaultToolkit().getImage("imgs/peo.png");
    Image water = Toolkit.getDefaultToolkit().getImage("imgs/water.png");
    Image marketInfo = Toolkit.getDefaultToolkit().getImage("imgs/new.png"); // 市场资讯图标
    Image selectionBox = Toolkit.getDefaultToolkit().getImage("imgs/selection_box.png"); // 选择框图片

    // 绘制
    void paintSelf(Graphics g) {
        g.drawImage(bg, 0, 200, null);
        g.drawImage(bg1, 0, 0, null);
        switch (GameWin.state) {
            case 0:
                drawWord(g, 80, Color.black, "开始：点击右键", 70, 400);
                drawWord(g, 60, Color.red, "游戏规则：", 70, 500);
                drawWord(g, 30, Color.black, "放出抓钩：点击左键", 70, 560);
                drawWord(g, 30, Color.black, "使用“大力神药”：点击右键", 70, 620);
                drawWord(g, 25, Color.black, "每轮关卡过关后可以在商店购买“大力神药”和市场情报", 70, 710);
                drawWord(g, 20, Color.black, "“大力神药”在抓住金块或石头时可快速收回金块或者爆破石头", 70, 750);
                drawWord(g, 20, Color.black, "市场情报提供各个资源的实时行情", 70, 770);
                drawWord(g, 20, Color.red, "注意：各个资源的实时行情跟随抓取比例变化", 70, 800);
                break;
            case 1:
                g.drawImage(peo, 310, 50, null);
                drawWord(g, 30, Color.black, "分数：" + count, 30, 150);

                // 绘制药水图标和数量
                g.drawImage(water, 550, 40, null);
                drawWord(g, 30, Color.black, "×" + waterNum, 610, 90);

                // 绘制市场资讯图标和数量
                g.drawImage(marketInfo, 550, 120, null);
                drawWord(g, 30, Color.black, "×" + marketInfoNum, 610, 170);

                // 关卡数&目标得分
                drawWord(g, 20, Color.black, "关卡：" + level, 30, 60);
                drawWord(g, 30, Color.black, "目标：" + goal, 30, 115);

                // 调整时间显示位置，避免与市场资讯图标重叠
                endTime = System.currentTimeMillis();
                long time = 20 - (endTime - startTime) / 1000;
                drawWord(g, 30, Color.black, "时间：" + (time > 0 ? time : 0), 30, 200);

                // 在游戏运行状态显示市场情报
                if (marketInfoNum > 0) {
                    drawWord(g, 25, Color.red, MarketSystem.getMarketMessage(), 30, 230);
                }
                break;
            case 2:
                // 绘制商店背景
                drawWord(g, 50, Color.red, "商店", 300, 250);

                // 绘制大力神药
                drawWord(g, 30, Color.black, "大力神药", 200, 380);
                g.drawImage(water, 350, 350, null);
                drawWord(g, 30, Color.black, "价格：" + waterPrice, 420, 380);

                // 绘制市场资讯图标和数量
                drawWord(g, 30, Color.black, "市场情报", 200, 480);
                g.drawImage(marketInfo, 350, 450, null); // 调整位置以显示市场情报选项
                drawWord(g, 30, Color.black, "价格：" + marketInfoPrice, 420, 480); // 显示市场情报价格

                // 绘制选择框
                if (selection == 1 || selection == 3) {
                    g.drawImage(selectionBox, 170, 350, null);
                }
                if (selection == 2 || selection == 3) {
                    g.drawImage(selectionBox, 170, 450, null);
                }

                // 绘制操作提示
                drawWord(g, 30, Color.black, "左键选择/取消，右键确认购买", 180, 600);
                drawWord(g, 30, Color.black, "当前选择：" + getSelectionText(), 200, 650);
                drawWord(g, 30, Color.black, "当前分数：" + count, 200, 700);

                if (shop) {
                    // 处理购买逻辑
                    if (selection == 1 && count >= waterPrice) {
                        count -= waterPrice;
                        waterNum++;
                    } else if (selection == 2 && count >= marketInfoPrice) {
                        count -= marketInfoPrice;
                        marketInfoNum++;
                    } else if (selection == 3 && count >= (waterPrice + marketInfoPrice)) {
                        count -= (waterPrice + marketInfoPrice);
                        waterNum++;
                        marketInfoNum++;
                    }

                    shop = false;
                    selection = 0;
                    GameWin.state = 1;
                    startTime = System.currentTimeMillis();
                }
                break;
            case 3:
                drawWord(g, 80, Color.cyan, "失败", 300, 350);
                drawWord(g, 80, Color.black, "分数：" + count, 200, 450);
                drawWord(g, 60, Color.black, "点击鼠标左键重新开始", 90, 550);
                break;
            case 4:
                drawWord(g, 80, Color.red, "恭喜过关", 250, 350);
                drawWord(g, 80, Color.black, "分数：" + count, 200, 450);
                drawWord(g, 60, Color.black, "点击鼠标左键重新开始", 90, 550);
                break;
            default:
        }
    }

    // 获取选择文本描述
    private String getSelectionText() {
        switch (selection) {
            case 0: return "未选择任何物品";
            case 1: return "购买大力神药";
            case 2: return "购买市场情报";
            case 3: return "购买大力神药和市场情报";
            default: return "";
        }
    }

    // t倒计时完成，f未完成倒计时
    boolean gameTime() {
        long time = (endTime - startTime) / 1000;
        if (time >= 20) {
            return true;
        }
        return false;
    }

    void reGame() {
        // 重置关卡
        level = 1;
        // 重置目标得分
        goal = (level * 500) + 550;
        // 重置药水数量
        waterNum = 3;
        // 重置药水状态
        waterFlag = false;
        // 重置市场情报道具数量
        marketInfoNum = 0;
        MarketSystem.resetPrices();
        MarketSystem.applyRandomEvent();
    }

    // 绘制字符串
    public static void drawWord(Graphics g, int size, Color color, String str, int x, int y) {
        g.setColor(color);
        g.setFont(new Font("宋体", Font.BOLD, size));
        String[] lines = str.split("\n");
        for (int i = 0; i < lines.length; i++) {
            g.drawString(lines[i], x, y + i * 30);
        }
    }
}