from pathlib import Path
import re
p=Path("tools/project_smoke_test.py")
s=p.read_text(encoding="utf-8")
old = """'ImageView.ScaleType.CENTER_CROP' in home_layout and 'int categoryCardHeight = dp(a, 112)' in home_layout and 'dp(a, categoryCardHeight)' not in home_layout"""
new = """'ImageView.ScaleType.CENTER_CROP' in home_layout and 'int categoryCardHeight = dp(a, homeCategoryCardHeightDp(a.getResources().getConfiguration().screenHeightDp))' in home_layout and 'dp(a, categoryCardHeight)' not in home_layout"""
if old not in s:
    raise SystemExit("Expected stale Home assertion was not found exactly; refusing to modify a different contract.")
s=s.replace(old,new,1)
p.write_text(s,encoding="utf-8")
