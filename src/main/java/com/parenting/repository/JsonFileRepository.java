package com.parenting.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * 通用 JSON 文件存储层
 * 启动时加载，修改后立即回写
 */
public class JsonFileRepository<T> {
    private static final Logger log = LoggerFactory.getLogger(JsonFileRepository.class);

    private final ObjectMapper mapper;
    private final File dataFile;
    private final TypeReference<List<T>> typeRef;
    private List<T> data;

    public JsonFileRepository(String filePath, TypeReference<List<T>> typeRef) {
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.dataFile = new File(filePath);
        this.typeRef = typeRef;
        this.data = new ArrayList<>();
        load();
    }

    /** 从 JSON 文件加载数据 */
    public synchronized void load() {
        if (!dataFile.exists()) {
            log.info("数据文件不存在，创建新文件: {}", dataFile.getAbsolutePath());
            data = new ArrayList<>();
            save();
            return;
        }
        try {
            data = mapper.readValue(dataFile, typeRef);
            if (data == null) data = new ArrayList<>();
            log.info("从 {} 加载了 {} 条记录", dataFile.getName(), data.size());
        } catch (IOException e) {
            log.error("加载数据文件失败: {}", dataFile.getAbsolutePath(), e);
            data = new ArrayList<>();
        }
    }

    /** 保存数据到 JSON 文件 */
    public synchronized void save() {
        try {
            dataFile.getParentFile().mkdirs();
            // 写入前备份旧文件
            if (dataFile.exists() && dataFile.length() > 0) {
                File backup = new File(dataFile.getAbsolutePath() + ".bak");
                java.nio.file.Files.copy(
                    dataFile.toPath(), backup.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );
            }
            mapper.writerWithDefaultPrettyPrinter().writeValue(dataFile, data);
        } catch (IOException e) {
            log.error("保存数据文件失败: {}", dataFile.getAbsolutePath(), e);
        }
    }

    public synchronized List<T> findAll() {
        return Collections.unmodifiableList(data);
    }

    public synchronized T findById(String id, IdGetter<T> idGetter) {
        return data.stream()
                .filter(item -> id.equals(idGetter.getId(item)))
                .findFirst().orElse(null);
    }

    public synchronized T add(T item, IdSetter<T> idSetter) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        idSetter.setId(item, id);
        data.add(item);
        save();
        return item;
    }

    public synchronized T update(String id, T updated, IdGetter<T> idGetter, IdSetter<T> idSetter) {
        for (int i = 0; i < data.size(); i++) {
            if (id.equals(idGetter.getId(data.get(i)))) {
                idSetter.setId(updated, id);  // 确保 ID 不丢失（前端可能未传 id 字段）
                data.set(i, updated);
                save();
                return updated;
            }
        }
        return null;
    }

    public synchronized boolean delete(String id, IdGetter<T> idGetter) {
        boolean removed = data.removeIf(item -> id.equals(idGetter.getId(item)));
        if (removed) save();
        return removed;
    }

    public synchronized int count() {
        return data.size();
    }

    @FunctionalInterface
    public interface IdGetter<T> {
        String getId(T item);
    }

    @FunctionalInterface
    public interface IdSetter<T> {
        void setId(T item, String id);
    }
}
