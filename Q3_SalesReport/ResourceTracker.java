package Q3_SalesReport;

import java.io.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Custom Reader and Writer decorators that count live open file handles
 * to experimentally prove resource leaks versus guaranteed closing.
 */
public class ResourceTracker {
    public static final AtomicInteger OPEN_HANDLES = new AtomicInteger(0);

    public static class TrackedBufferedReader extends BufferedReader {
        private boolean closed = false;
        private final String resourceName;

        public TrackedBufferedReader(Reader in, String resourceName) {
            super(in);
            this.resourceName = resourceName;
            OPEN_HANDLES.incrementAndGet();
        }

        @Override
        public void close() throws IOException {
            if (!closed) {
                closed = true;
                OPEN_HANDLES.decrementAndGet();
            }
            super.close();
        }

        public String getResourceName() { return resourceName; }
        public boolean isClosed() { return closed; }
    }

    public static class TrackedBufferedWriter extends BufferedWriter {
        private boolean closed = false;
        private final String resourceName;

        public TrackedBufferedWriter(Writer out, String resourceName) {
            super(out);
            this.resourceName = resourceName;
            OPEN_HANDLES.incrementAndGet();
        }

        @Override
        public void close() throws IOException {
            if (!closed) {
                closed = true;
                OPEN_HANDLES.decrementAndGet();
            }
            super.close();
        }

        public String getResourceName() { return resourceName; }
        public boolean isClosed() { return closed; }
    }
}
