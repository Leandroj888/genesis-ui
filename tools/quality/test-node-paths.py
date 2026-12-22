"""Verifica a preparação idempotente e a preservação de instalações inesperadas."""
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

class NodePathsTest(unittest.TestCase):
    def test_prepares_and_reuses_one_installation(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = self.prepare(temporary)
            for _ in range(2):
                result = self.run_script(root)
                self.assertEqual(result.returncode, 0, result.stderr)
                self.assertEqual((root / "node_modules").readlink(), Path("typescript/node_modules"))
            self.assertEqual((root / "node_modules/marker").read_text(), "preservado")

    def test_rejects_existing_directory_and_unexpected_link(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = self.prepare(temporary)
            (root / "node_modules").mkdir()
            marker = root / "node_modules/user-file"
            marker.write_text("preservado")
            self.assertNotEqual(self.run_script(root).returncode, 0)
            self.assertEqual(marker.read_text(), "preservado")
            marker.unlink()
            (root / "node_modules").rmdir()
            (root / "node_modules").symlink_to("other-installation")
            self.assertNotEqual(self.run_script(root).returncode, 0)
            self.assertEqual((root / "node_modules").readlink(), Path("other-installation"))

    def prepare(self, temporary):
        root = Path(temporary)
        (root / "typescript/node_modules").mkdir(parents=True)
        (root / "typescript/node_modules/marker").write_text("preservado")
        (root / "tools/quality").mkdir(parents=True)
        shutil.copy2(Path(__file__).with_name("prepare-node-paths.sh"), root / "tools/quality/prepare-node-paths.sh")
        return root

    def run_script(self, root):
        return subprocess.run(["sh", str(root / "tools/quality/prepare-node-paths.sh")], text=True, capture_output=True)

if __name__ == "__main__":
    unittest.main()
