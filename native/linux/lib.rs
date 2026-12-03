mod abi;

use serde_json::Value;

fn dispatch(operation: &str, _: &Value) -> Result<Value, String> {
    match operation {
        "text" => Err("Linux has no portable desktop text share-sheet API.".into()),
        _ => Err("Unknown share operation.".into()),
    }
}
