import {ElMessageBox} from "element-plus";

export const usernamePattern = /^[A-Za-z0-9_]{4,20}$/;
export const nicknamePattern = /^[A-Za-z0-9\u4e00-\u9fa5]{1,10}$/;
export const telPattern = /^1\d{10}$/;
export const emailPattern = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(?:\.[A-Za-z0-9-]+)*\.(?:com|net|org|cn|edu|gov)(?:\.cn)?$/i;

const makeValidator = (validateFn) => {
    return (_, value, callback) => {
        try {
            validateFn(value);
            callback();
        } catch (error) {
            callback(new Error(error.message));
        }
    };
};

export const requiredRule = (message) => ({
    required: true,
    message,
    trigger: ["blur", "change"]
});

export const usernameRules = [
    {
        validator: makeValidator(validateUsernameValue),
        trigger: ["blur", "change"]
    }
];

export const nicknameRules = [
    {
        validator: makeValidator(validateNicknameValue),
        trigger: ["blur", "change"]
    }
];

export const passwordRules = [
    {
        validator: makeValidator(validatePasswordValue),
        trigger: ["blur", "change"]
    }
];

export const telRules = [
    {
        validator: makeValidator(validateTelValue),
        trigger: ["blur", "change"]
    }
];

export const emailRules = [
    {
        validator: makeValidator(validateEmailValue),
        trigger: ["blur", "change"]
    }
];

export const codeRules = [
    requiredRule("请输入验证码")
];

export function validateUsernameValue(value) {
    const target = (value || "").trim();
    if (!target) {
        throw new Error("请输入用户名");
    }
    if (!usernamePattern.test(target)) {
        throw new Error("用户名仅支持4到20位字母、数字或下划线");
    }
}

export function validateNicknameValue(value) {
    const target = (value || "").trim();
    if (!target) {
        throw new Error("请输入昵称");
    }
    if (!nicknamePattern.test(target)) {
        throw new Error("昵称不能包含特殊符号，且长度需在10个字符以内");
    }
}

export function validatePasswordValue(value) {
    const target = (value || "").trim();
    if (!target) {
        throw new Error("请输入密码");
    }
    if (target.length < 8 || target.length > 13 || /\s/.test(target)) {
        throw new Error("密码长度需在8至13位之间，且不能包含空格");
    }
}

export function validateTelValue(value) {
    const target = (value || "").trim();
    if (!target) {
        throw new Error("请输入手机号");
    }
    if (!telPattern.test(target)) {
        throw new Error("手机号必须为11位有效号码");
    }
}

export function validateEmailValue(value) {
    const target = (value || "").trim();
    if (!target) {
        throw new Error("请输入邮箱");
    }
    if (!emailPattern.test(target)) {
        throw new Error("邮箱格式不正确，请输入常见邮箱后缀，如 .com、.cn、.com.cn");
    }
}

export async function showValidationAlert(message) {
    await ElMessageBox.alert(message, "提示", {
        type: "warning",
        confirmButtonText: "知道了"
    });
}

export async function validateFormWithAlert(formRef) {
    if (!formRef?.value) {
        return false;
    }
    try {
        const result = await new Promise((resolve, reject) => {
            formRef.value.validate((valid, fields) => {
                if (valid) {
                    resolve(true);
                    return;
                }
                reject({fields});
            });
        });
        return Boolean(result);
    } catch (error) {
        const firstMessage = getFirstValidationMessage(error);
        await showValidationAlert(firstMessage || "请检查表单内容后再提交");
        return false;
    }
}

export async function showDebugCodeIfNeeded(result) {
    const data = result?.data;
    if (data?.mockMode && data?.debugCode) {
        await ElMessageBox.alert(
            `当前为开发模式，验证码是：${data.debugCode}`,
            "开发模式提示",
            {
                type: "info",
                confirmButtonText: "我知道了"
            }
        );
    }
}

function getFirstValidationMessage(error) {
    const fields = error?.fields || error;
    if (!fields || typeof fields !== "object") {
        return "";
    }
    const firstField = Object.values(fields)[0];
    if (Array.isArray(firstField) && firstField.length > 0) {
        return firstField[0]?.message || "";
    }
    return "";
}
