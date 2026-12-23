package com.company;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class GameWin extends JFrame {
    // 0未开始，1运行中，2商店，3失败，4胜利
    static int state = 0;
    // 存储金块、石块、钻石
    List<Object> objectList = new ArrayList<>();

    Bg bg = new Bg();
    Line line = new Line(this);

    {
        // 是否可以放置
        boolean isPlace = true;
        for (int i = 0; i < 11; i++) {
            double random = Math.random();
            Gold gold; // 存放当前生成的金块
            if (random < 0.3) {
                gold = new GoldMini();
            } else if (random < 0.7) {
                gold = new Gold();
            } else {
                gold = new GoldPlus();
            }
            for (Object obj : objectList) {
                if (gold.getRec().intersects(obj.getRec())) {
                    // 不可放置
                    isPlace = false;
                }
            }
            if (isPlace) {
                objectList.add(gold);
            } else {
                isPlace = true;
                i--;
            }
        }
        for (int i = 0; i < 5; i++) {
            Rock rock = new Rock();
            for (Object obj : objectList) {
                if (rock.getRec().intersects(obj.getRec())) {
                    isPlace = false;
                }
            }
            if (isPlace) {
                objectList.add(rock);
            } else {
                isPlace = true;
                i--;
            }
        }
        // 钻石生成逻辑
        for (int i = 0; i < 2; i++) {
            Diamond diamond = new Diamond();
            for (Object obj : objectList) {
                if (diamond.getRec().intersects(obj.getRec())) {
                    isPlace = false;
                }
            }
            if (isPlace) {
                objectList.add(diamond);
            } else {
                isPlace = true;
                i--;
            }
        }
        MarketSystem.resetPrices();
        MarketSystem.applyRandomEvent();
    }

    Image offScreenImage;

    void launch() {
        this.setVisible(true);
        this.setSize(768, 1000);
        this.setLocationRelativeTo(null);
        this.setTitle("黄金矿工");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                switch (state) {
                    case 0:
                        if (e.getButton() == 3) {
                            state = 1;
                            bg.startTime = System.currentTimeMillis();
                        }
                        break;
                    case 1:
                        if (e.getButton() == 1 && line.state == 0) {
                            line.state = 1;
                        }
                        if (e.getButton() == 3 && line.state == 3 && Bg.waterNum > 0) {
                            Bg.waterFlag = true;
                            Bg.waterNum--;
                        }
                        break;
                    case 2:
                        if (e.getButton() == 1) {
                            // 处理商店选择逻辑
                            int clickY = e.getY();
                            if (clickY >= 350 && clickY <= 400) {
                                // 点击了大力神药
                                if (bg.selection == 1) {
                                    bg.selection = 0; // 取消选择
                                } else if (bg.selection == 3) {
                                    bg.selection = 2; // 只保留市场情报
                                } else {
                                    bg.selection += 1; // 添加选择
                                }
                            } else if (clickY >= 450 && clickY <= 500) {
                                // 点击了市场情报
                                if (bg.selection == 2) {
                                    bg.selection = 0; // 取消选择
                                } else if (bg.selection == 3) {
                                    bg.selection = 1; // 只保留大力神药
                                } else {
                                    bg.selection += 2; // 添加选择
                                }
                            }
                        } else if (e.getButton() == 3) {
                            // 右键确认购买
                            bg.shop = true;
                        }
                        break;
                    case 3:
                    case 4:
                        if (e.getButton() == 1) {
                            state = 0;
                            bg.reGame();
                            line.reGame();
                            // 重新生成物体
                            objectList.clear();
                            boolean isPlace = true;
                            for (int i = 0; i < 11; i++) {
                                double random = Math.random();
                                Gold gold; // 存放当前生成的金块
                                if (random < 0.3) {
                                    gold = new GoldMini();
                                } else if (random < 0.7) {
                                    gold = new Gold();
                                } else {
                                    gold = new GoldPlus();
                                }
                                for (Object obj : objectList) {
                                    if (gold.getRec().intersects(obj.getRec())) {
                                        // 不可放置
                                        isPlace = false;
                                    }
                                }
                                if (isPlace) {
                                    objectList.add(gold);
                                } else {
                                    isPlace = true;
                                    i--;
                                }
                            }
                            for (int i = 0; i < 5; i++) {
                                Rock rock = new Rock();
                                for (Object obj : objectList) {
                                    if (rock.getRec().intersects(obj.getRec())) {
                                        isPlace = false;
                                    }
                                }
                                if (isPlace) {
                                    objectList.add(rock);
                                } else {
                                    isPlace = true;
                                    i--;
                                }
                            }
                            // 添加钻石生成逻辑
                            for (int i = 0; i < 2; i++) {
                                Diamond diamond = new Diamond();
                                for (Object obj : objectList) {
                                    if (diamond.getRec().intersects(obj.getRec())) {
                                        isPlace = false;
                                    }
                                }
                                if (isPlace) {
                                    objectList.add(diamond);
                                } else {
                                    isPlace = true;
                                    i--;
                                }
                            }
                            MarketSystem.resetPrices();
                            MarketSystem.applyRandomEvent();
                        }
                        break;
                    default:
                }
            }
        });

        // 确保游戏开始时线和钩爪的状态正确
        line.state = 0;
        line.n = 0;
        line.length = 100;

        // 游戏主循环
        while (true) {
            repaint();
            nextLevel();
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    // 下一关
    public void nextLevel() {
        if (bg.gameTime() && state == 1) {
            if (Bg.count >= bg.goal) {
                if (Bg.level == 10) {
                    state = 4;
                } else {
                    state = 2;
                    // 进入商店时减少市场情报数量
                    if (Bg.marketInfoNum > 0) {
                        Bg.marketInfoNum--;
                    }
                    // 更新关卡和目标分数
                    Bg.level++;
                    bg.goal = (Bg.level * 500) + 550;
                }
            } else {
                state = 3;
            }
            // 重置游戏元素
            bg.waterFlag = false;
            line.reGame();
            objectList.clear();
            MarketSystem.resetPrices();
            MarketSystem.applyRandomEvent();

            // 重新生成物体
            boolean isPlace = true;
            for (int i = 0; i < 11; i++) {
                double random = Math.random();
                Gold gold;
                if (random < 0.3) {
                    gold = new GoldMini();
                } else if (random < 0.7) {
                    gold = new Gold();
                } else {
                    gold = new GoldPlus();
                }
                for (Object obj : objectList) {
                    if (gold.getRec().intersects(obj.getRec())) {
                        isPlace = false;
                    }
                }
                if (isPlace) {
                    objectList.add(gold);
                } else {
                    isPlace = true;
                    i--;
                }
            }
            for (int i = 0; i < 5; i++) {
                Rock rock = new Rock();
                for (Object obj : objectList) {
                    if (rock.getRec().intersects(obj.getRec())) {
                        isPlace = false;
                    }
                }
                if (isPlace) {
                    objectList.add(rock);
                } else {
                    isPlace = true;
                    i--;
                }
            }
            for (int i = 0; i < 2; i++) {
                Diamond diamond = new Diamond();
                for (Object obj : objectList) {
                    if (diamond.getRec().intersects(obj.getRec())) {
                        isPlace = false;
                    }
                }
                if (isPlace) {
                    objectList.add(diamond);
                } else {
                    isPlace = true;
                    i--;
                }
            }
        }
    }

    @Override
    public void paint(Graphics g) {
        offScreenImage = this.createImage(768, 1000);
        Graphics gImage = offScreenImage.getGraphics();

        bg.paintSelf(gImage);
        if (state == 1) {
            // 绘制金块、石块、钻石
            for (Object obj : objectList) {
                obj.paintSelf(gImage);
            }
            // 绘制红线
            line.paintSelf(gImage);
        }
        g.drawImage(offScreenImage, 0, 0, null);
    }

    public static void main(String[] args) {
        GameWin game = new GameWin();
        game.launch();
    }
}