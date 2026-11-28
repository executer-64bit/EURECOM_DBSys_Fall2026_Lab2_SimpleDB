package simpledb.file;

public class BlockStats {
    // Store the number of blocks read and written, broken down by file

    @Override
    public String toString() {
        // TODO: Prints the statistics
        return super.toString();
    }

    public void logReadBlock(BlockId blk) {
        // TODO: updates the statistics based on the reading of a block
    }

    public void logWrittenBlock(BlockId blk) {
        // updates the statistics based on the writing of a block.
    }

    public void reset() {
        // TODO: clears the stored statistics up to this point.
    }

    public int getReadCount(String file) {
        // TODO: returns the number of blocks read for the specified file.
        return 0;
    }

    public int getWriteCount(String file) {
        // TODO: returns the number of blocks written for the specified file.
        return 0;
    }

    public int getTotalReads() {
        // TODO: returns the total number of read operations across all files.
        return 0;
    }

    public int getTotalWrites() {
        // TODO: returns the total number of write operations across all files.
        return 0;
    }
}
