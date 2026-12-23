import java.util.Comparator;
import java.util.List;

public class SortUtil {
    public static <T> void sort(List<T> list, Comparator<? super T> cmp) {
        for (int i = 1; i < list.size(); i++) {          // insertion sort
            T key = list.get(i);
            int j = i - 1;
            while (j >= 0 && cmp.compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }

    public static <T extends Comparable<? super T>> void sort(List<T> list) {
        sort(list, Comparator.naturalOrder());
    }
}
