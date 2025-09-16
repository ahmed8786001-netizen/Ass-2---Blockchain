import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Date;

class Block {
    public int index;
    public long timestamp;
    public String data;
    public String previousHash;
    public String hash;
    public int nonce;

    public Block(int index, String data, String previousHash) {
        this.index = index;
        this.timestamp = new Date().getTime();
        this.data = data;
        this.previousHash = previousHash;
        this.nonce = 0;
        this.hash = calculateHash();
    }

    public String calculateHash() {
        try {
            String input = index + Long.toString(timestamp) + data + previousHash + nonce;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes("UTF-8"));
            StringBuilder buffer = new StringBuilder();
            for (byte b : hashBytes) buffer.append(String.format("%02x", b));
            return buffer.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void mineBlock(int difficulty) {
        String target = new String(new char[difficulty]).replace('\0', '0');
        while (!hash.substring(0, difficulty).equals(target)) {
            nonce++;
            hash = calculateHash();
        }
        System.out.println("Block mined: " + hash);
    }
}

class Blockchain {
    public ArrayList<Block> chain;
    public int difficulty = 3;

    public Blockchain() {
        chain = new ArrayList<>();
        chain.add(new Block(0, "Genesis Block", "0"));
    }

    public void addBlock(String data) {
        Block prev = chain.get(chain.size() - 1);
        Block newBlock = new Block(chain.size(), data, prev.hash);
        newBlock.mineBlock(difficulty);
        chain.add(newBlock);
    }

    public boolean isChainValid() {
        for (int i = 1; i < chain.size(); i++) {
            Block curr = chain.get(i);
            Block prev = chain.get(i - 1);

            if (!curr.hash.equals(curr.calculateHash())) return false;
            if (!curr.previousHash.equals(prev.hash)) return false;
        }
        return true;
    }

    public void explorer() {
        for (Block block : chain) {
            System.out.println("Index: " + block.index);
            System.out.println("Data: " + block.data);
            System.out.println("Hash: " + block.hash);
            System.out.println("PrevHash: " + block.previousHash);
            System.out.println("---------------------------");
        }
    }
}

public class CentralBlockchain {
    public static void main(String[] args) {
        Blockchain myChain = new Blockchain();

        myChain.addBlock("First transaction");
        myChain.addBlock("Second transaction");
        myChain.addBlock("Third transaction");

        System.out.println("\nBlockchain Explorer:");
        myChain.explorer();

        System.out.println("\nIs blockchain valid? " + myChain.isChainValid());
    }
}
