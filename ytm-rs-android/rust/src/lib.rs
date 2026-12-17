use jni::objects::JClass;
use jni::sys::jstring;
use jni::JNIEnv;

#[no_mangle]
pub extern "system" fn Java_org_grapedjuice_ytm_android_MainActivity_nativeStatus(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let message = "Rust native adapter loaded. Playback and upstream backend are not wired yet.";
    env.new_string(message)
        .expect("could not allocate Java string")
        .into_raw()
}
