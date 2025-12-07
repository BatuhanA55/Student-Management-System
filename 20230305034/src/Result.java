public class Result<T> { // (4) Generic class

    private boolean success;
    private String message;
    private T data;

    public Result(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public T getData() { // (4) Generic tip T
        return data;
    }

    @Override
    public String toString() {
        return (success ? "SUCCESS: " : "ERROR: ") + message +
                (data != null ? " | Data: " + data : "");
    }

    // (4) Generic method örneği
    public static <E> void printList(java.util.List<E> list) { // generic method
        for (E item : list) {
            System.out.println(item);
        }
    }
}
