package com.company;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class MarketSystem {
    private static final Random random = new Random();
    private static final String[] EVENTS = {"GOLD_RUSH", "DIAMOND_GLUT", "ECONOMY_CRASH", "MINER_STRIKE", "JEWELRY_SHOW", "GOLD_DISCOVERY"};
    private static final Map<String, Double> priceFactors = new HashMap<>();
    private static Map<String, Integer> captureCounts = new HashMap<>();
    private static int totalCaptured = 0;

    // 初始化价格因子
    static {
        resetPrices();
    }

    public static void resetPrices() {
        priceFactors.put("GoldMini", 1.0);
        priceFactors.put("Gold", 1.0);
        priceFactors.put("GoldPlus", 1.0);
        priceFactors.put("Diamond", 1.0);
        priceFactors.put("Rock", 1.0);
        captureCounts.clear();
        totalCaptured = 0;
    }

    // 应用随机市场事件
    public static void applyRandomEvent() {
        String event = EVENTS[random.nextInt(EVENTS.length)];
        switch (event) {
            case "GOLD_RUSH":
                priceFactors.put("Gold", priceFactors.get("Gold") * 1.2);
                priceFactors.put("GoldPlus", priceFactors.get("GoldPlus") * 1.1);
                break;
            case "DIAMOND_GLUT":
                priceFactors.put("Diamond", priceFactors.get("Diamond") * 0.8);
                break;
            case "ECONOMY_CRASH":
                priceFactors.put("Gold", priceFactors.get("Gold") * 0.8);
                priceFactors.put("GoldPlus", priceFactors.get("GoldPlus") * 0.85);
                priceFactors.put("Diamond", priceFactors.get("Diamond") * 0.7);
                break;
            case "MINER_STRIKE":
                priceFactors.put("Rock", priceFactors.get("Rock") * 1.2);
                break;
            case "JEWELRY_SHOW":
                priceFactors.put("Diamond", priceFactors.get("Diamond") * 1.5);
                break;
            case "GOLD_DISCOVERY":
                priceFactors.put("Gold", priceFactors.get("Gold") * 0.7);
                priceFactors.put("GoldPlus", priceFactors.get("GoldPlus") * 0.75); 
                break;
        }
    }

    // 根据抓取比例动态调整价格
    public static void adjustPricesByCaptureRatio(String itemType) {
        captureCounts.put(itemType, captureCounts.getOrDefault(itemType, 0) + 1);
        totalCaptured++;
        for (String type : captureCounts.keySet()) {
            double ratio = (double) captureCounts.get(type) / totalCaptured;
            // 抓取比例越高，价格下降越多
            double adjustment = 1.0 - (ratio * 0.3); // 调整为0.3
            priceFactors.put(type, priceFactors.get(type) * adjustment);
        }
    }

    // 获取物品当前价格因子
    public static double getPriceFactor(String itemType) {
        return priceFactors.getOrDefault(itemType, 1.0);
    }

    // 获取市场消息 - 优化显示格式
    public static String getMarketMessage() {
        StringBuilder sb = new StringBuilder();
        Map<String, String> chineseNames = new HashMap<>();
        chineseNames.put("GoldMini", "小金块");
        chineseNames.put("Gold", "金块");
        chineseNames.put("GoldPlus", "大金块");
        chineseNames.put("Diamond", "钻石");
        chineseNames.put("Rock", "石头");

        priceFactors.forEach((k, v) -> {
            String chineseName = chineseNames.get(k);
            if (v > 1.0) {
                sb.append(chineseName).append(" ↑").append(String.format("%.0f", (v - 1) * 100)).append("%\n");
            } else if (v < 1.0) {
                sb.append(chineseName).append(" ↓").append(String.format("%.0f", (1 - v) * 100)).append("%\n");
            } else {
                sb.append(chineseName).append(" 平稳\n");
            }
        });
        return sb.toString();
    }
}