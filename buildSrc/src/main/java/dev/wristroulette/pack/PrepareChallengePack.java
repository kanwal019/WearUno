package dev.wristroulette.pack;

import java.io.IOException;
import javax.inject.Inject;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileSystemOperations;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.InputFiles;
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

    @InputFiles
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract ConfigurableFileCollection getPack();

    @OutputDirectory
    public abstract DirectoryProperty getAssets();

    @Inject
    protected abstract FileSystemOperations getFiles();

    @TaskAction
    public void prepare() throws IOException {
        // The English pack arrives in #33. Sync also removes stale assets if it disappears.
        if (!getPack().isEmpty()) {
            var validator = new ChallengePackValidator(getSchemaFile().get().getAsFile().toPath());
            validator.validate(getPack().getSingleFile().toPath());
        }
        getFiles().sync(spec -> {
            spec.into(getAssets());
            if (!getPack().isEmpty()) {
                spec.into("packs", packs -> packs.from(getPack(), getNotice()));
            }
        });
    }
}
