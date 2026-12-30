package dev.wristroulette.pack;

import java.io.IOException;
import javax.inject.Inject;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileSystemOperations;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;

public abstract class PrepareChallengePack extends DefaultTask {
    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    public abstract RegularFileProperty getSchemaFile();

    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    public abstract RegularFileProperty getNotice();

    @InputFile
    @PathSensitive(PathSensitivity.NAME_ONLY)
    public abstract RegularFileProperty getPackFile();

    @OutputDirectory
    public abstract DirectoryProperty getAssets();

    @Inject
    protected abstract FileSystemOperations getFiles();

    @TaskAction
    public void prepare() throws IOException {
        var validator = new ChallengePackValidator(getSchemaFile().get().getAsFile().toPath());
        validator.validate(getPackFile().get().getAsFile().toPath());
        getFiles().sync(spec -> {
            spec.into(getAssets());
            spec.into("packs", packs -> packs.from(getPackFile(), getNotice()));
        });
    }
}
