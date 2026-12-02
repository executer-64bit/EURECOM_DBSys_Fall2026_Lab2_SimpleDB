package simpledb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.File;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import simpledb.buffer.Buffer;
import simpledb.buffer.BufferMgr;
import simpledb.file.BlockId;
import simpledb.file.FileMgr;
import simpledb.log.LogMgr;

public class TestBufferRepAlgorithms {
	private FileMgr fm;
    private LogMgr lm;
    private BufferMgr bm;

    private static final int NUM_BUFFS = 3;
    private static final String TEST_DB_DIR = "myTest";
    private static final int BLOCK_SIZE = 400;

    @BeforeEach
    public void setUp() {
        File dbDir = new File(TEST_DB_DIR);
        dbDir.mkdirs();
        fm = new FileMgr(dbDir, BLOCK_SIZE);
        lm = new LogMgr(fm, "replacement.log");
    }

    @Test
    public void testReplacementComparison() {
    	System.out.println("Running with Naive");
    	System.setProperty("simpledb.replacement", "NAIVE");
    	bm = new BufferMgr(fm, lm, NUM_BUFFS);
    	
    	BlockId blk1 = new BlockId("myFile", 1);
    	BlockId blk2 = new BlockId("myFile", 2);
    	BlockId blk3 = new BlockId("myFile", 3);
    	BlockId blk4 = new BlockId("myFile", 4);
    	
    	Buffer n1 = bm.pin(blk1);
    	Buffer n2 = bm.pin(blk2);
    	Buffer n3 = bm.pin(blk3);
    	
    	assertEquals(0, bm.available(), "Should be a full pool");
    	
    	bm.unpin(n3);
    	bm.unpin(n2);
    	System.out.println("Unpin b3 and b2, Naive should assign the first slot found. So b2");
    	
    	Buffer n4 = bm.pin(blk4);
    	
    	printBufferPoolState();
    	
    	System.out.println("Running with FIFO");
    	System.setProperty("simpledb.replacement", "FIFO");
    	bm = new BufferMgr(fm, lm, NUM_BUFFS);
    	
    	Buffer f1 = bm.pin(blk1);
    	Buffer f2 = bm.pin(blk2);
    	Buffer f3 = bm.pin(blk3);
    	
    	//bm.unpin(f3);
    	bm.unpin(f1);
    	bm.unpin(f2);
    	
    	System.out.println("Unpin b1 and b2, FIFO should assign the oldest slot found. So b1");
    	
    	Buffer f4 = bm.pin(blk4);
    	
    	printBufferPoolState();
    	
    	
    	System.out.println("Running with LRU");
    	System.setProperty("simpledb.replacement", "LRU");
    	bm = new BufferMgr(fm, lm, NUM_BUFFS);
    	
    	Buffer l1 = bm.pin(blk1);
    	Buffer l2 = bm.pin(blk2);
    	Buffer l3 = bm.pin(blk3);
    	
    	System.out.println("Update last access of blk1");
    	bm.unpin(l1);
    	l1 = bm.pin(blk1);
    	
    	bm.unpin(l1);
    	bm.unpin(l2);
    	bm.unpin(l3);
    	
    	System.out.println("All unpinned, the LRU should evict now blk2");
    	
    	Buffer l4 = bm.pin(blk4);
    	
    	printBufferPoolState();
    }
    
    public void printBufferPoolState() {
    	System.out.println("Current buf pool state");
    	//System.out.println("Available buf: " + bm.available());
    	Buffer[] pool = bm.getBufferPool();
        for (int i = 0; i < pool.length; i++) {
            BlockId b = pool[i].block();
            String blockName = (b != null) ? (b.fileName() + " block " + b.number()) : "Empty";
            System.out.println("  Slot " + i + ": " + blockName + " | Pinned: " + pool[i].isPinned());
        }
    }
}
