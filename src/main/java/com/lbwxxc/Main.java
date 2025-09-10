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

    public Main() {
        header = new Node<>(null, null, MAX_LEVEL);
        nodeCount = 0;
        skipListLevel = 0;
    }

    public static void main(String[] args ) {
        Main<Integer, Integer> skiplist = new Main<>();
        Scanner scanner = new Scanner(System.in);
        String[] nkm = scanner.nextLine().split(" ");
        int N = Integer.parseInt(nkm[0]);
        int K = Integer.parseInt(nkm[1]);
        int M = Integer.parseInt(nkm[2]);

        for (int i = 0; i < N; i++) {
            String[] kv = scanner.nextLine().split(" ");
            int key = Integer.parseInt(kv[0]);
            int value = Integer.parseInt(kv[1]);
            if (skiplist.insertNode(key, value)) {
                System.out.println("Insert Success");
            } else {
                System.out.println("Insert Failed");
            }
        }

        for (int i = 0; i < K; i++) {
            int deleteKey = scanner.nextInt();
            skiplist.deleteNode(deleteKey);
        }

        for (int i = 0; i < M; i++) {
            int key = scanner.nextInt();
            if (skiplist.searchNode(key)) {
                System.out.println("Search Success");
            } else {
                System.out.println("Search Failed");
            }
        }

        scanner.close();
    }

    public void displaySkipList() {
        Node<K, V> current = header;
        for (int i = skipListLevel; i >= 0; i--) {
            System.out.print("Level " + i + ": ");
            while (current.forwards.get(i) != null) {
                System.out.print(current.key + ":" +  current.value);
                if (current.forwards.get(i) != null) {
                    current = current.forwards.get(i);
                    System.out.print(";");
                } else {
                    System.out.println("\n");
                }
            }
            current = header;
        }
    }

    public synchronized boolean deleteNode(K key) {
        ArrayList<Node<K, V>> delete = new ArrayList<>(Collections.nCopies(MAX_LEVEL + 1, null));
        Node<K, V> current = header;
        for (int i = skipListLevel; i >= 0; i--) {
            // 查找 key 的前驱节点
            while (current.forwards.get(i) != null && current.forwards.get(i).key.compareTo(key) < 0) {
                current = current.forwards.get(i);
            }
            delete.set(i, current);
        }
        current = current.forwards.get(0);

        if (current != null && current.key.compareTo(key) == 0) {
            for (int i = 0; i < this.skipListLevel; i++) {

                if (delete.get(i).forwards.get(i) != current) break;

                delete.get(i).forwards.set(i, current.forwards.get(i));
            }

            // 更新跳表的高度
            while (this.skipListLevel > 0 && this.header.forwards.get(skipListLevel) == null) {
                skipListLevel--;
            }
            nodeCount--;
            return true;
        }

        return false;
    }

    /**
     * 在跳表中插入一个新元素
     * @param key 插入节点的键
     * @param value 插入节点的值
     * @return 如果新插入的节点的 key 已存在，则更新该 key 对应的节点的 value
     */
    public synchronized boolean insertNode(K key, V value) {
        Node<K, V> current = this.header;
        // 用于在各层更新引用的数组
        ArrayList<Node<K, V>> update = new ArrayList<>(Collections.nCopies(MAX_LEVEL + 1, null));

        // 从最高层向下搜索插入位置
        for (int i = this.skipListLevel; i >= 0; i--) {
            // 寻找当前层中最接近且小于 key 的节点
            while (current.forwards.get(i) != null && current.forwards.get(i).getKey().compareTo(key) < 0) {
                current = current.forwards.get(i);
            }
            // 保存每层中该节点，以便后续插入时更新引用关系
            update.set(i, current);
        }

        // 移动到最底层的下一节点，准备插入操作
        current = current.forwards.get(0);
        // 检查待插入的节点的 key 是否已经存在
        if (current != null && current.getKey().compareTo(key) == 0) {
            // 已经存在，更新 key 对应的 value
            current.setValue(value);
            return true;
        }

        int randomLevel = generateRandomLevel();
        if (current == null || current.getKey().compareTo(key) != 0) {
            if (randomLevel > skipListLevel) {
                for (int i = skipListLevel + 1; i < randomLevel + 1; i++) {
                    update.set(i, header);
                }
                skipListLevel = randomLevel;
            }

            Node<K, V> insertNode = createNode(key, value, randomLevel);
            // 必须是 randomLevel
            // 例如，假设跳表当前的最高层 skipListLevel 是 10。现在要插入一个新节点，并为它生成了一个随机层数 randomLevel 为 3。
            // 代码中的 for 循环会试图从 i = 0 循环到 i = 10 (skipListLevel)。
            //当循环进行到 i = 4 时，程序会尝试执行 insertNode.forwards.set(4, ...)。
            //然而，insertNode 的 forwards 列表是根据 randomLevel = 3 创建的，其合法的最大索引是 3。因此，访问索引 4 会导致程序抛出 java.lang.IndexOutOfBoundsException 异常而崩溃。
            for (int i = 0; i <= randomLevel; i++) {
                insertNode.forwards.set(i, update.get(i).forwards.get(i));
                update.get(i).forwards.set(i, insertNode);
            }
            nodeCount++;
            return true;
        }

        return false;
    }

    /**
     * 搜索跳表中是否存在键为 key 的节点
     * @param key 待查找节点的 key
     * @return 跳表中存在键为 key 的键值对返回 true，不存在返回 false
     */
    public boolean searchNode(K key) {
        // 定义一个变量 current，初始化为跳表的头节点 header
        Node<K, V> current = this.header;
        // 从跳表的最高层开始搜索
        for (int i = this.skipListLevel; i >= 0; i--) {
            // 遍历当前层级，直到下一个节点的键值大于或等于待查找的键值
            while (current.forwards.get(i) != null && current.forwards.get(i).getKey().compareTo(key) < 0) {
                // 移动到当前层的下一个节点
                current = current.forwards.get(i);
            }
            // 当前节点的下一个节点的键值大于待查找的键值时，进行下沉到下一层
            // 下沉操作通过循环的 i-- 实现
        }
        // 检查当前层（最底层）的下一个节点的键值是否为待查找的键值
        current = current.forwards.get(0);
        // 找到返回 true，未找到返回 false
        return current != null && current.getKey().compareTo(key) == 0;
    }

    /**
     * SkipList 类中创建 Node 的方法
     * @param key 待插入节点的 key
     * @param value 待插入节点的 value
     * @param level 待插入节点所在的层级
     * @return 返回创建后的该节点
     */
    private Node<K, V> createNode(K key, V value, int level) {
        return new Node<>(key, value, level);
    }

    // 随机生成节点的层数
    private static int generateRandomLevel() {
        int level = 0;
        while (new Random().nextInt(2) == 1) {
            level++;
        }
        return Math.min(MAX_LEVEL, level);
    }


    public static class Node<K extends Comparable<K>, V> {
        K key;
        V value;
        // 节点所在的层级，当 level = 2 时，表示当前的节点会出现在跳表中的第 2 层和第 1 层
        int level;
        // 该节点在每一层的下一个节点的引用, forwards.get(i) 指向该节点在第 i 层的下一个节点
        ArrayList<Node<K,V>> forwards;
        public Node(K key, V value, int level) {
            this.key = key;
            this.value = value;
            this.level = level;
            forwards = new ArrayList<>(Collections.nCopies(level + 1, null));
        }

        public Node() {
            forwards = new ArrayList<>(Collections.nCopies(level + 1, null));
        }

        public K getKey() {
            return key;
        }

        public void setKey(K key) {
            this.key = key;
        }

        public V getValue() {
            return value;
        }

        public void setValue(V value) {
            this.value = value;
        }

        public int getLevel() {
            return level;
        }

        public void setLevel(int level) {
            this.level = level;
        }

        public ArrayList<Node<K, V>> getForwards() {
            return forwards;
        }

        public void setForwards(ArrayList<Node<K, V>> forwards) {
            this.forwards = forwards;
        }
    }
}
