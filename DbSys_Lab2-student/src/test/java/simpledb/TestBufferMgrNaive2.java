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

public class TestBufferMgrNaive2 {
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
        //Set system property to use NAIVE replacement
        System.setProperty("simpledb.replacement", "FIFO");
        fm = new FileMgr(dbDir, BLOCK_SIZE);
        lm = new LogMgr(fm, "ctest.log");
        //Create BufferMgr, which will look into system property to choose the replacement policy
        bm = new BufferMgr(fm, lm, NUM_BUFFS);
    }

    @Test
    public void testVerySimpleBasicPinAndUnpin() {
    	BlockId blk1 = new BlockId("myFile", 1);
    	BlockId blk2 = new BlockId("myFile", 2);
    	BlockId blk3 = new BlockId("myFile", 3);
    	
    	assertNotNull(blk1, "blk1 no exist");
    	
    	Buffer buf1 = bm.pin(blk1);
    	Buffer buf2 = bm.pin(blk2);
    	
    	//assertEquals(NUM_BUFFS, bm.available(), "Error: there are more available");
    }
    
    @Test
    public void testPoolExhaustion() {
    	BlockId blk0 = new BlockId("FileNaive", 0);
    	BlockId blk1 = new BlockId("FileNaive", 1);
    	BlockId blk2 = new BlockId("FileNaive", 2);
    	BlockId blk3 = new BlockId("FileNaive", 3);
    	
    	bm.pin(blk0);
    	bm.pin(blk3);
    	bm.pin(blk2);
    	
    	Buffer b3 = bm.pin(blk1);
    	//assertNull(b3, "Pin when pool is totally full");
    }
    
    @Test
    public void testAlwaysPicksFirstAvailable() {
    	BlockId blk0 = new BlockId("ActiveNode", 0);
    	BlockId blk1 = new BlockId("ActiveNode", 1);
    	BlockId blk2 = new BlockId("ActiveNode", 2);
    	BlockId blk3 = new BlockId("ActiveNode", 3);
    	
    	Buffer b0 = bm.pin(blk0);
    	Buffer b1 = bm.pin(blk1);
    	Buffer b2 = bm.pin(blk3);
    	
    	assertEquals(0, bm.available(), "All buffers should be pinned");
    	
    	bm.unpin(b2);
    	bm.unpin(b1);
    	
    	System.out.println("Buffers unpinned - Slot 2 and 1 available");
    	
    	Buffer b7 = bm.pin(blk2);
    	
    	//assertSame(b2, b1, "Algorithm should have taken b1 as the first one available");
    }
}
