import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Utils {
    public static List<String> readCsv(String path) throws Exception {
        if (!Files.exists(Paths.get(path))) return List.of();
        return Files.readAllLines(Paths.get(path));
    }
    public static void writeCsv(String path, List<String> rows) throws Exception {
        Files.write(Paths.get(path), rows, StandardCharsets.UTF_8);
    }

    public static String[] splitCsv(String line, int n){
        String[] raw = line.split(",", -1);
        if (raw.length<n){
            String[] r = new String[n];
            Arrays.fill(r,"");
            for (int i=0;i<raw.length;i++) r[i]=raw[i];
            return r;
        }
        return raw;
    }

    public static <T> List<String> concat(String header, List<T> list, Function<T,String> toCsv){
        return Stream.concat(Stream.of(header), list.stream().map(toCsv)).collect(Collectors.toList());
    }

    public static Set<String> validGrades(){
        return new LinkedHashSet<>(Arrays.asList("A","B+","B","C+","C","D+","D","F"));
    }
}
