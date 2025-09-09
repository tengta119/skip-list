package com.lbwxxc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.Scanner;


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

    private static int generateRandomLevel() {
        int level = 1;
        while (new Random().nextInt(2) == 1) {
            level++;
        }
        return Math.min(MAX_LEVEL, level);
    }


    public static class Node<K extends Comparable<K>, V> {
        K key;
        V value;
        int level;
        ArrayList<Node<K,V>> forward;
        public Node(K key, V value, int level) {
            this.key = key;
            this.value = value;
            this.level = level;
            forward = new ArrayList<>(Collections.nCopies(level + 1, null));
        }

        public K getKey() {
            return key;
        }
        public V getValue() {
            return value;
        }

        public Node() {

        }
    }
}
