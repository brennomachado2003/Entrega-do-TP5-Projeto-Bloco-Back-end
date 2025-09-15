package org.example.model;

import lombok.Getter;
import lombok.Setter;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public abstract class Modal<T extends Modal<T>>{
    @Getter
    @Setter
    protected long id;
    protected String csvFileName;
    protected List<String> excludeFields = new ArrayList<>();


    public Modal(String csvFileName) {
        this.csvFileName = csvFileName;
        this.excludeFields.add("csvFileName");
        this.excludeFields.add("excludeFields");

    }

    @SuppressWarnings("unchecked")
    public T fromCsv(String linha) {
        try {
            T obj = (T) this.getClass().getDeclaredConstructor().newInstance();

            Field[] fieldsPai = this.getClass().getSuperclass().getDeclaredFields();
            Field[] fields = this.getClass().getDeclaredFields();

            List<Field> allFields = new ArrayList<>();
            for (Field f : fieldsPai) {
                if (!excludeFields.contains(f.getName())) {
                    allFields.add(f);
                }
            }
            allFields.addAll(Arrays.asList(fields));

            String[] values = linha.split(",");

            for (int i = 0; i < allFields.size(); i++) {
                Field f = allFields.get(i);
                f.setAccessible(true);
                String valor = values[i];

                if (f.getType().equals(long.class) || f.getType().equals(Long.class)) {
                    f.set(obj, Long.parseLong(valor));
                } else if (f.getType().equals(int.class) || f.getType().equals(Integer.class)) {
                    f.set(obj, Integer.parseInt(valor));
                } else if (f.getType().equals(double.class) || f.getType().equals(Double.class)) {
                    f.set(obj, Double.parseDouble(valor));
                } else if (f.getType().equals(LocalDateTime.class)) {
                    f.set(obj, LocalDateTime.parse(valor));
                } else {
                    f.set(obj, valor);
                }
            }

            return obj;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void writeAll(List<T> all) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFileName))){
            writer.write(csvHerder((Class<T>) this.getClass()));
            writer.newLine();
            for (T obj : all) {
                writer.write(obj.toCsv((Class<T>) this.getClass()));
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String getFieldValue(T obj, String field) {
        try {
            var f = obj.getClass().getDeclaredField(field);
            f.setAccessible(true);
            Object value = f.get(obj);
            return value != null ? value.toString() : null;

        } catch (NoSuchFieldException | IllegalAccessException e) {
            return null;
        }
    }

    private List<String> gerarAllFieldsHerder(Class<T> clazz){
        Field[] fieldsPai = clazz.getSuperclass().getDeclaredFields();
        Field[] fields = clazz.getDeclaredFields();
        List<String> heders = new ArrayList<>();

        for (Field field : fieldsPai) {
            if (!excludeFields.contains(field.getName())) {
                heders.add(field.getName());
            }
        }
        for (Field field : fields) {
            if (!excludeFields.contains(field.getName())) {
                heders.add(field.getName());
            }
        }
        return heders;
    }

    private String gerarAllFieldsAtibutos(Class<T> clazz){
        Field[] fieldsPai = clazz.getSuperclass().getDeclaredFields();
        Field[] fields = clazz.getDeclaredFields();
        List<String> values = new ArrayList<>();

        for (Field field : fieldsPai) {
            try {
                if (!excludeFields.contains(field.getName())) {
                    field.setAccessible(true);
                    Object value = field.get(this);

                    if(value instanceof Modal<?> modalObj){
                        values.add(modalObj.gerarAllFieldsAtibutos((Class) modalObj.getClass())
                                .replace(",", "|"));
                    }else {
                        values.add(value != null ? value.toString() : "");
                    }
                }
            }
            catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        for (Field field : fields) {
            try {
                if (!excludeFields.contains(field.getName())) {
                    field.setAccessible(true);
                    Object value = field.get(this);

                    if(value instanceof Modal<?> modalObj){
                        values.add(modalObj.gerarAllFieldsAtibutos((Class) modalObj.getClass())
                                .replace(",", "|"));
                    }else {
                        values.add(value != null ? value.toString() : "");
                    }
                }
            }
            catch (IllegalAccessException e) {
                e.printStackTrace();
            }

        }
        return String.join(",", values);
    }

    public long nextId() {
        Long id = null;
        try {
            id = Files.lines(Paths.get(csvFileName))
                    .skip(1) // pula o header
                    .map(line -> line.split(",")[0])
                    .mapToLong(Long::parseLong)
                    .max()
                    .orElse(0) + 1;
        } catch (IOException e) {
            System.out.println("Erro ao gerar o id da linha " + csvFileName);
        }
        return id;
    }

    public String toCsv(Class<T> clazz){
        if(this.id == 0){
            this.id = nextId();
        }
        return gerarAllFieldsAtibutos(clazz);
    }

    public String csvHerder(Class<T> clazz){
        List<String> heders = this.gerarAllFieldsHerder(clazz);
        return String.join(",", heders);
    }

    public List<T> listAll() {
        List<T> lista = new ArrayList<>();
        try {
            lista = Files.lines(Paths.get(csvFileName)).skip(1).map(this::fromCsv).collect(Collectors.toList());
        } catch (IOException e) {
            System.out.println("Erro ao ler o linha " + csvFileName);
        }
        return lista;
    }

    public List<T> list(String field, String value, boolean exat) {
        List<T> all = listAll();
        List<T> lista = new ArrayList<>();
        try {
            lista = all.stream().filter(onj -> {
                String filderValue = getFieldValue(onj, field);
                if(filderValue == null) return false;
                return exat ? filderValue.equals(value) : filderValue.contains(value);
            }).collect(Collectors.toList());
        }
        catch (Exception e){
            System.out.println("Erro ao listar os produtos");
        }
        return lista;
    }

    public T findId(long id) {
        return listAll().stream().filter(obj -> obj.getId() == id).findFirst().orElse(null);
    }

    public void save(){
        boolean fileExists = Files.exists(Paths.get(csvFileName));
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFileName, true))) {
            if(!fileExists){
                writer.write(csvHerder((Class<T>) this.getClass()));
                writer.newLine();
            }
            writer.write(toCsv((Class<T>) this.getClass()));
            writer.newLine();
        }
        catch (IOException e) {
            System.out.println("Erro ao salvar o arquivo");;
        }
    }

    public boolean update(long id, T obj) {
        List<T> all = listAll();
        boolean update = false;
        for (int i = 0; i<all.size(); i++) {
            if(all.get(i).getId() == id){
                obj.setId(id);
                all.set(i, obj);
                update = true;
                break;
            }
        }
        if(update){
            writeAll(all);
        }
        return update;
    }

    public boolean delete(long id) {
        List<T> all = listAll();
        boolean delete = all.removeIf(obj -> obj.getId() == id);
        if(delete){
            writeAll(all);
        }
        return delete;
    }
}
