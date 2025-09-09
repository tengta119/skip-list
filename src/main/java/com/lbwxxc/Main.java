package com.lbwxxc;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;


public class Main<K extends Comparable<K>, V> {

    // 跳表的最大高度
    public static final int MAX_LEVEL = 32;
    // 跳表的头节点
    private Node<K, V> header;  // 头节点
    // 跳表中的节点数量
    private int nodeCount;
    // 跳表当前的最高层级
    private int skipListLevel;
    // 数据持久化保存文件路径
    public static final String STORE_FILE = "./store";

    public static void main( String[] args ) {

    }

    // 随机生成节点的层数
    private static int generateRandomLevel() {
        int level = 1;
        while (new Random().nextInt(2) == 1) {
            level++;
        }
        return Math.min(MAX_LEVEL, level);
    }


    @NoArgsConstructor
    @Data
    public static class Node<K extends Comparable<K>, V> {
        K key;
        V value;
        // 节点所在的层级，当 level = 2 时，表示当前的节点会出现在跳表中的第 2 层和第 1 层
        int level;
        // forward.get(i) 指向该节点在第 i 层的下一个节点
        ArrayList<Node<K,V>> forward;
        public Node(K key, V value, int level) {
            this.key = key;
            this.value = value;
            this.level = level;
            forward = new ArrayList<>(Collections.nCopies(level + 1, null));
        }

    }
}
